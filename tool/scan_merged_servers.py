"""扫描各平台榜单，生成合服表 merged_servers_table.json。

合服 = 几个区服共用同一批玩家，榜单里是「同一批角色、数值略有差异」。因此不能
直接比对 XML 内容或条目（同组内不同服的数值、个别名次会实时抖动），这里用相邻
区服榜单的「角色名集合重合度」（Jaccard）切分：相邻两服几乎全是同一批人时归为一组。
实测组与组之间重合度为 0（不同组的玩家完全不重合），分界非常干净。

用法：
    python tool/scan_merged_servers.py                     # 全平台扫描并写回 tool/merged_servers_table.json
    python tool/scan_merged_servers.py --platform qqGame --platform 7k7k   # 只扫指定平台，其余沿用旧表
    python tool/scan_merged_servers.py --kind wealth       # 换一个榜交叉验证
    python tool/scan_merged_servers.py --max4399 900       # 指定扫描上限

产物格式（与 App 端 HonorMergedServers 的解析约定一致）：
    {
      "version": 2026120601,
      "platforms": { "hl4399": ["2-6", "129-192"], "qqZone": ["1-8"], "qqGame": ["6-8"], "7k7k": ["1-21"] }
    }
`version` 是「日期 + 当日序号」：同一天重复生成会递增，跨天从 01 重新开始；App 端拿
内置表、本地表、云端表的 version 比大小，用最新的那份。
区间写法 `a-b`；组与组之间不重叠；合服表里没有出现的区服就是独立服。

注意：某个区服抓取失败会影响相似度比较；连续 404 的号（已合并、没有独立榜单）会按
最近的两个存在服判断，并归入所在组。跑完看到 missing 非空就先确认那些号是否真不存在。
"""
import argparse
import concurrent.futures
import datetime
import json
import pathlib
import sys
import urllib.request
import xml.etree.ElementTree as ET

ROOT = pathlib.Path(__file__).resolve().parent.parent

PLATFORMS = {
    "hl4399": ("https://q.ms.huanlecdn.com/4399/cdn.123u.com/rank/", 900),
    "qqZone": ("https://cdn-qq-ms.123u.com/cdn.qq.123u.com/rank/", 26),
    "t3366": ("https://cdn-qq-ms.123u.com/cdn.3366.123u.com/rank/", 6),
    "qqGame": ("https://td-qqgame-ms.123u.com/rank/", 8),
    "7k7k": ("https://q.ms.huanlecdn.com/7k7k/cdn.123u.com/rank/", 21),
}

# 榜单文件名与主体名属性：和 App 端 HonorRankKind 保持一致。
KINDS = {
    "experience": ("sum_point_rank.xml", "role_name"),
    "wealth": ("sum_consume_rank.xml", "role_name"),
    "arena": ("sum_experiencepoint_rank.xml", "role_name"),
    "consortia": ("sum_consortia_rank.xml", "name"),
}
UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
TIMEOUT = 20
CONCURRENCY = 20
RETRIES = 4


def fetch_names(base, server, file_name, name_attr):
    """抓一个服，返回角色名集合；抓取或解析失败返回 None。"""
    url = f"{base}{server}/{file_name}"
    for _ in range(RETRIES):
        try:
            request = urllib.request.Request(url, headers={"User-Agent": UA})
            with urllib.request.urlopen(request, timeout=TIMEOUT) as response:
                root = ET.fromstring(response.read())
            return frozenset(
                name for item in root.iter("item") if (name := (item.get(name_attr) or "").strip())
            )
        except Exception:
            continue
    return None


def scan_platform(platform_id, kind, server_max):
    base, _ = PLATFORMS[platform_id]
    file_name, name_attr = KINDS[kind]

    def one(server):
        return server, fetch_names(base, server, file_name, name_attr)

    result, missing = {}, []
    with concurrent.futures.ThreadPoolExecutor(max_workers=CONCURRENCY) as pool:
        for server, names in pool.map(one, range(1, server_max + 1)):
            if names is None:
                missing.append(server)
            elif names:
                result[server] = names
    return result, missing


def overlap(a, b):
    return len(a & b) / max(1, len(a | b))


def group_servers(names_by_server, threshold):
    """按相邻区服的角色重合度切段，只留长度 >= 2 的段。

    不要求区服号连续：中间有 404（已合并、没有独立榜单）时，用最近的两个存在服比较，
    相似度高就继续归入同组；展开时把缺号一并算进区间（647~649 这类）。
    """
    groups, current = [], []
    for server in sorted(names_by_server):
        if current and overlap(names_by_server[current[-1]], names_by_server[server]) < threshold:
            groups.append(current)
            current = []
        current.append(server)
    if current:
        groups.append(current)
    return [group for group in groups if len(group) >= 2]


def span_label(group):
    """一个组合并成一段区间：组内首尾相连，中间的缺号也归入该组。"""
    return f"{group[0]}" if group[-1] == group[0] else f"{group[0]}-{group[-1]}"


def read_version(path):
    """上一次产物的版本号；文件不存在或损坏时按 0 处理。"""
    try:
        return int(json.loads(path.read_text(encoding="utf-8")).get("version", 0))
    except Exception:
        return 0


def next_version(last):
    """日期前缀 + 当日序号，且至少比上一次大 1：两份内容不同的表不能共用一个版本号。"""
    today = int(datetime.date.today().strftime("%Y%m%d"))
    return max(today * 100 + 1, last + 1)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--kind", default="experience", choices=sorted(KINDS))
    parser.add_argument("--threshold", type=float, default=0.9, help="相邻区服判为同一合服组的最低重合度")
    parser.add_argument("--max4399", type=int, default=None)
    parser.add_argument(
        "--platform",
        action="append",
        choices=sorted(PLATFORMS),
        help="只扫描指定平台（可重复；缺省全部）。未扫描的平台沿用旧表里的区间",
    )
    parser.add_argument("--out", default=str(ROOT / "tool/merged_servers_table.json"), help="写入 JSON 的路径")
    parser.add_argument("--version", type=int, default=None, help="版本代号；缺省按日期与上次产物递增")
    args = parser.parse_args()

    # 只扫部分平台时，没扫的平台沿用旧表里的区间，避免把其它平台的合服数据抹掉。
    old_platforms = {}
    try:
        old_platforms = json.loads(pathlib.Path(args.out).read_text(encoding="utf-8")).get("platforms", {})
    except Exception:
        pass

    selected = args.platform or list(PLATFORMS)
    platforms = {platform_id: old_platforms[platform_id] for platform_id in old_platforms if platform_id not in selected}
    for platform_id, (_, default_max) in PLATFORMS.items():
        if platform_id not in selected:
            continue
        server_max = args.max4399 if platform_id == "hl4399" and args.max4399 else default_max
        names, missing = scan_platform(platform_id, args.kind, server_max)
        groups = group_servers(names, args.threshold)
        platforms[platform_id] = [span_label(group) for group in groups]
        merged = sum(len(group) for group in groups)
        print(f"{platform_id}: {len(names)}/{server_max} servers, {len(groups)} groups covering {merged} servers")
        for group in groups:
            holes = sorted(set(range(group[0], group[-1] + 1)) - set(group))
            note = f", holes {holes}" if holes else ""
            print(f"  {span_label(group)}  ({len(group)} servers{note})")
        if missing:
            print(f"  !! missing (fetch failed): {missing}")

    path = pathlib.Path(args.out)
    version = args.version if args.version else next_version(read_version(path))
    payload = {
        "version": version,
        "platforms": platforms,
    }
    path.write_text(json.dumps(payload, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
    print(f"version: {version}")
    print(f"written: {path}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
