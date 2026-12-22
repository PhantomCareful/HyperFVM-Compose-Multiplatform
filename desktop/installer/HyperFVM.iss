; HyperFVM 桌面端安装包（Inno Setup 6）
;
; 为什么不用 jpackage 的 MSI：那套界面是 Windows Installer 自带的老式对话框，
; 停在 Win95 风格，没有「创建桌面快捷方式」选项，装完不能直接启动，
; 卸载也只能走控制面板，没有向导。Inno Setup 这四条一次解决。
;
; 编译入口：Gradle 任务 :desktop:packageInnoSetup，或直接用 Inno Setup 的 IDE 打开本文件。

#ifndef AppVersion
  #define AppVersion "1.0.0"
#endif

; 双包产物后缀：不含公会页的精简包为空，含公会页的完整包由 Gradle 传 /DVariantSuffix=-Consortia。
#ifndef VariantSuffix
  #define VariantSuffix ""
#endif

#define AppName "HyperFVM"
#define AppPublisher "HyperFVM"
#define AppExeName "HyperFVM.exe"
; createReleaseDistributable 的产物目录（release 构建类型挂了 AppCDS）；本文件位于 desktop/installer 下。
#define DistDir "..\build\compose\binaries\main-release\app\HyperFVM"

[Setup]
; AppId 是卸载条目的唯一身份：一旦发布就不要改，否则升级会被当成另一个程序重新装一份。
AppId={{9C1F6E52-4A73-4C1E-9B0D-7B2E5A8D3F14}
AppName={#AppName}
AppVersion={#AppVersion}
AppVerName={#AppName} {#AppVersion}
AppPublisher={#AppPublisher}
; 按用户安装到 %LOCALAPPDATA%\Programs：不弹 UAC，应用目录归当前用户所有、可写，
; AppCDS 共享归档（-XX:SharedArchiveFile=$APPDIR/app.jsa）才能落盘。
; 旧的管理员安装（Program Files）需要先手动卸载一次，否则会被当成升级装到只读目录。
DefaultDirName={userpf}\{#AppName}
DefaultGroupName={#AppName}
; 开始菜单文件夹自动建，不再单独占一页向导。
DisableProgramGroupPage=yes
; 装进用户目录不需要提权；卸载项只登记到当前用户。
PrivilegesRequired=lowest
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible
OutputDir=..\build\compose\binaries\main-release\inno
; 输出文件名不带版本号：精简包 HyperFVM-Windows.exe，完整包 HyperFVM-Windows-Consortia.exe。
OutputBaseFilename=HyperFVM-Windows{#VariantSuffix}
Compression=lzma2/max
SolidCompression=yes
; Inno 6 的现代向导样式：单页式配色 + 大图标页头，和 MSI 那套完全不是一回事。
WizardStyle=modern
; 高分屏按比例放大，4K 下不至于一行小字看不清。
WizardSizePercent=110
UninstallDisplayName={#AppName}
UninstallDisplayIcon={app}\{#AppExeName}
; 由 tool/make_desktop_icon.ps1 从 Android 自适应图标生成，和 exe 内嵌的是同一张。
SetupIconFile=HyperFVM.ico

[Languages]
; 简体中文的 .isl 没有随 Inno Setup 主程序分发（只有日韩等 30 种），所以随脚本存放一份，
; 相对路径由 ISCC 按本文件所在目录解析。
Name: "chinesesimplified"; MessagesFile: "ChineseSimplified.isl"
Name: "english"; MessagesFile: "compiler:Default.isl"

[Tasks]
; 「是否创建桌面快捷方式」由用户勾选，默认勾上。
Name: "desktopicon"; Description: "{cm:CreateDesktopIcon}"; GroupDescription: "{cm:AdditionalIcons}"

[InstallDelete]
; 升级安装时旧版本的 AppCDS 归档对新 jar 已经失效（classpath 里的 jar 名带内容哈希），
; 删掉后由安装收尾的 --cds-train 重新生成一份匹配当前版本与本机的归档。
Type: files; Name: "{app}\app\app.jsa"

[UninstallDelete]
; Inno 只记录安装时写入的文件：运行时生成的 AppCDS 归档、整个 app / runtime 目录，
; 以及 %APPDATA% / %LOCALAPPDATA% 下的数据包、缓存（配置包、解析索引）都不在记录里。
; 这里按目录整体递归删除，保证卸载后不留下任何应用数据；TEMP 训练目录与「图片」目录在 [Code] 里清理。
Type: filesandordirs; Name: "{app}\app"
Type: filesandordirs; Name: "{app}\runtime"
Type: filesandordirs; Name: "{userappdata}\HyperFVM"
Type: filesandordirs; Name: "{localappdata}\HyperFVM"

[Files]
; app.jsa 必须由目标机器安装后自己生成，打包目录里即使残留开发机测出来的归档也不带走。
Source: "{#DistDir}\*"; DestDir: "{app}"; Excludes: "app\app.jsa"; Flags: ignoreversion recursesubdirs createallsubdirs
; 快捷方式指向这个独立的 ico，而不取 exe 内嵌图标：
; 资源管理器把图标按「文件路径」缓存，同一个路径被旧版本占过时会一直显示旧图标，
; 换一个图标来源路径就不会串。
Source: "HyperFVM.ico"; DestDir: "{app}"; Flags: ignoreversion

[Icons]
Name: "{group}\{#AppName}"; Filename: "{app}\{#AppExeName}"; IconFilename: "{app}\HyperFVM.ico"
Name: "{group}\{cm:UninstallProgram,{#AppName}}"; Filename: "{uninstallexe}"
Name: "{autodesktop}\{#AppName}"; Filename: "{app}\{#AppExeName}"; IconFilename: "{app}\HyperFVM.ico"; Tasks: desktopicon

[Run]
; 先静默跑一遍完整启动流程：窗口摆到屏幕外、用临时数据目录，跑完正常退出，
; 由 JVM 在退出阶段把新版 AppCDS 归档写进 app\app.jsa。升级后第一次打开也是热启动，
; 不必再冷加载好几秒；放在「立即运行」之前，点完成时归档已经就绪。
Filename: "{app}\{#AppExeName}"; Parameters: "--cds-train"; StatusMsg: "正在优化启动速度…"; Flags: runhidden waituntilterminated
; 结束页的「立即运行」勾选框；静默安装时跳过，避免装完就弹窗。
Filename: "{app}\{#AppExeName}"; Description: "{cm:LaunchProgram,{#StringChange(AppName, '&', '&&')}}"; Flags: nowait postinstall skipifsilent

[Code]
const
  TilePropertiesKey = 'Software\Microsoft\Windows\CurrentVersion\Start\TileProperties';

var
  // 卸载前记下的安装目录（小写、去掉末尾反斜杠）：清理注册表时用来识别位于自定义
  // 安装目录下的 unins000.exe 等路径，usDone 阶段不再依赖可能失效的常量。
  AppDirLower: String;

function ContainsText(Text, Needle: String): Boolean;
begin
  Result := Pos(LowerCase(Needle), LowerCase(Text)) > 0;
end;

function StartsWithAppDir(Path: String): Boolean;
var
  LowerPath: String;
begin
  Result := False;
  if AppDirLower = '' then
    Exit;
  LowerPath := LowerCase(Path);
  if Copy(LowerPath, 1, Length(AppDirLower)) <> AppDirLower then
    Exit;
  Result := (Length(LowerPath) = Length(AppDirLower)) or
    (Copy(LowerPath, Length(AppDirLower) + 1, 1) = '\');
end;

// 判断系统记录里的路径是否属于本应用：带应用名（安装包、开发机历史路径等），
// 或位于当前安装目录下（覆盖 unins000.exe 这种名字本身不带应用名的文件）。
function IsOurPath(Path: String): Boolean;
begin
  Result := ContainsText(Path, 'HyperFVM') or StartsWithAppDir(Path);
end;

// 开始菜单磁贴缓存的键路径：首层是 W~盘符（如 W~D:），后面按目录逐层拆开，
// 去掉 W~ 前缀后再与安装目录对比；带应用名的历史路径则直接命中。
function IsOurTilePath(const Joined: String): Boolean;
var
  Unprefixed: String;
begin
  if (Length(Joined) > 2) and (Copy(Joined, 1, 2) = 'W~') then
    Unprefixed := Copy(Joined, 3, Length(Joined) - 2)
  else
    Unprefixed := Joined;
  Result := IsOurPath(Joined) or IsOurPath(Unprefixed);
end;

function ParentKeyOf(const Key: String): String;
var
  I: Integer;
begin
  Result := '';
  for I := Length(Key) downto 1 do
    if Key[I] = '\' then begin
      Result := Copy(Key, 1, I - 1);
      Exit;
    end;
end;

// 删掉应用对应的子键后，把沿途已经变空的目录键一并回收，不留空壳。
procedure PruneEmptyKeys(const StartKey: String);
var
  P: String;
begin
  P := StartKey;
  while (Length(P) > Length(TilePropertiesKey)) and RegDeleteKeyIfEmpty(HKCU, P) do
    P := ParentKeyOf(P);
end;

// 递归清理开始菜单磁贴缓存：TileProperties 把应用路径存成多层子键
// （如 TileProperties\W~D:\Softwares_Common\HyperFVM），不是值名，需要沿路径累计匹配。
procedure CleanupTileProperties(const ParentKey, JoinedPath: String; Depth: Integer);
var
  SubKeys: TArrayOfString;
  I: Integer;
  SubKey, NextJoined: String;
begin
  if Depth > 32 then
    Exit;
  if not RegGetSubkeyNames(HKCU, ParentKey, SubKeys) then
    Exit;
  for I := 0 to GetArrayLength(SubKeys) - 1 do begin
    if JoinedPath = '' then
      NextJoined := SubKeys[I]
    else
      NextJoined := JoinedPath + '\' + SubKeys[I];
    SubKey := ParentKey + '\' + SubKeys[I];
    if IsOurTilePath(NextJoined) then begin
      RegDeleteKeyIncludingSubkeys(HKCU, SubKey);
      PruneEmptyKeys(ParentKey);
    end else
      CleanupTileProperties(SubKey, NextJoined, Depth + 1);
  end;
end;

function Rot13Text(S: String): String;
var
  I, Code: Integer;
begin
  Result := '';
  for I := 1 to Length(S) do begin
    Code := Ord(S[I]);
    if (Code >= 65) and (Code <= 90) then
      Result := Result + Chr(65 + (Code - 65 + 13) mod 26)
    else if (Code >= 97) and (Code <= 122) then
      Result := Result + Chr(97 + (Code - 97 + 13) mod 26)
    else
      Result := Result + S[I];
  end;
end;

// 枚举子键下的值，值名匹配的删除。MuiCache、兼容性助手、FeatureUsage、JumplistData
// 都把 exe 路径直接存成值名。
procedure DeleteMatchingValues(const SubKey: String);
var
  Names: TArrayOfString;
  I: Integer;
begin
  if not RegGetValueNames(HKCU, SubKey, Names) then
    Exit;
  for I := 0 to GetArrayLength(Names) - 1 do
    if IsOurPath(Names[I]) then
      RegDeleteValue(HKCU, SubKey, Names[I]);
end;

// UserAssist 的值名是 ROT13 编码的路径，解码后再匹配。
procedure DeleteUserAssistValues(const SubKey: String);
var
  Names: TArrayOfString;
  I: Integer;
begin
  if not RegGetValueNames(HKCU, SubKey, Names) then
    Exit;
  for I := 0 to GetArrayLength(Names) - 1 do
    if IsOurPath(Rot13Text(Names[I])) then
      RegDeleteValue(HKCU, SubKey, Names[I]);
end;

// 清理 Windows 为应用留下的使用痕迹。这些都是系统按 exe 路径自动记录的，
// 不在 Inno 的卸载清单里，不删的话第三方卸载工具扫描时就会显示一堆残留。
procedure CleanupRegistry();
var
  SubKeys: TArrayOfString;
  I: Integer;
  SubKey, ExePath: String;
begin
  // 资源管理器的应用名称/公司缓存（值名：exe 路径 + .FriendlyAppName / .ApplicationCompany）。
  DeleteMatchingValues('Software\Classes\Local Settings\Software\Microsoft\Windows\Shell\MuiCache');

  // 兼容性助手与兼容性标志（值名：exe 路径）。
  DeleteMatchingValues('Software\Microsoft\Windows NT\CurrentVersion\AppCompatFlags\Compatibility Assistant\Store');
  DeleteMatchingValues('Software\Microsoft\Windows NT\CurrentVersion\AppCompatFlags\Layers');

  // 开始菜单 / 搜索的功能使用计数（AppSwitched 等，值名：exe 路径）。
  if RegGetSubkeyNames(HKCU, 'Software\Microsoft\Windows\CurrentVersion\Explorer\FeatureUsage', SubKeys) then
    for I := 0 to GetArrayLength(SubKeys) - 1 do
      DeleteMatchingValues('Software\Microsoft\Windows\CurrentVersion\Explorer\FeatureUsage\' + SubKeys[I]);

  // 搜索 / 跳转列表缓存（值名：exe 路径）。
  DeleteMatchingValues('Software\Microsoft\Windows\CurrentVersion\Search\JumplistData');

  // 资源管理器使用统计 UserAssist（值名：ROT13 编码的路径）。
  if RegGetSubkeyNames(HKCU, 'Software\Microsoft\Windows\CurrentVersion\Explorer\UserAssist', SubKeys) then
    for I := 0 to GetArrayLength(SubKeys) - 1 do
      DeleteUserAssistValues('Software\Microsoft\Windows\CurrentVersion\Explorer\UserAssist\' + SubKeys[I] + '\Count');

  // Windows 11 托盘图标设置（子键即一个 exe 的图标配置）。
  if RegGetSubkeyNames(HKCU, 'Control Panel\NotifyIconSettings', SubKeys) then
    for I := 0 to GetArrayLength(SubKeys) - 1 do begin
      SubKey := 'Control Panel\NotifyIconSettings\' + SubKeys[I];
      if RegQueryStringValue(HKCU, SubKey, 'ExecutablePath', ExePath) and IsOurPath(ExePath) then
        RegDeleteKeyIncludingSubkeys(HKCU, SubKey);
    end;

  // 开始菜单磁贴缓存：应用路径被拆成多层子键（TileProperties\W~D:\...\HyperFVM）。
  CleanupTileProperties(TilePropertiesKey, '', 0);
end;

// 应用是托盘常驻的，窗口关了进程还在：覆盖安装时旧 exe 一直被占用，复制文件会失败。
// 所以在开始写文件前把旧进程结束掉（应用没有未保存的文档，强杀是安全的）。
// HyperFVM.exe 没在运行时 taskkill 返回 128，忽略即可。
procedure CurStepChanged(CurStep: TSetupStep);
var
  ResultCode: Integer;
begin
  if CurStep = ssInstall then
    Exec('taskkill.exe', '/IM {#AppExeName} /F', '', SW_HIDE, ewWaitUntilTerminated, ResultCode);
end;

// 卸载同理：用户往往没关掉托盘里的应用就来卸载，occupied 的 exe / jar / app.jsa 删不掉，
// 会残留整个应用目录。在真正开始删除前先强杀所有 HyperFVM.exe（含 jpackage 启动器拉起的子进程），
// 等它彻底退出释放文件句柄后再卸载。
// 卸载收尾（usDone）再把 Windows 按 exe 路径自动记录的使用痕迹一并清掉。
procedure CurUninstallStepChanged(CurUninstallStep: TUninstallStep);
var
  ResultCode: Integer;
  UserProfile, TempDir: String;
begin
  if CurUninstallStep = usUninstall then begin
    AppDirLower := LowerCase(ExpandConstant('{app}'));
    if (Length(AppDirLower) > 3) and (Copy(AppDirLower, Length(AppDirLower), 1) = '\') then
      AppDirLower := Copy(AppDirLower, 1, Length(AppDirLower) - 1);
    Exec('taskkill.exe', '/IM {#AppExeName} /F', '', SW_HIDE, ewWaitUntilTerminated, ResultCode);
    Sleep(300);
  end else if CurUninstallStep = usDone then begin
    // [UninstallDelete] 已删主要数据目录；这里兜底「图片\HyperFVM」（Inno 没有 userprofile
    // 常量）与 CDS 训练临时目录。
    UserProfile := GetEnv('USERPROFILE');
    if UserProfile <> '' then
      DelTree(UserProfile + '\Pictures\HyperFVM', True, True, True);
    TempDir := GetEnv('TEMP');
    if TempDir <> '' then
      DelTree(TempDir + '\HyperFVM-cds-train', True, True, True);
    CleanupRegistry();
  end;
end;
