package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 鲈鱼：普通卡，竞技类，CSV `card_data_1.csv` 的「鲈鱼」一行。
 *
 * 形态：鲈鱼 → 美味鲈鱼 → 龙门鲈鱼。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条攻击力曲线。
 * CSV 的 `skill` 写的是「该防御卡不支持技能」，技能一栏不展示。
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图 id 取自 `card_desc.xml` 的同名道具。
 * 没有可展示的分解兑换数据。
 * 食神谱记在 [cookeries]；没有图鉴，也没有真爱结晶。
 *
 * 售后服务：竞技类直接打对方场上的卡片（随机攻击任意位置的一张卡），
 * 自己不发子弹，既不挂拐卡槽位，也不做攻击力计算。
 */
internal object PerchCard : DefenseCard {

    override val id: String = "x11150034"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "鲈鱼",
            image = "x11150034",
            stage = CardStage.Base,
            ability = "随机攻击对方任意位置上的一张卡片",
        ),
        CardForm(
            name = "美味鲈鱼",
            image = "x1115003e",
            stage = CardStage.First,
            ability = "能量消耗减少",
        ),
        CardForm(
            name = "龙门鲈鱼",
            image = "x1115003f",
            stage = CardStage.Second,
            ability = "有50%的概率随机攻击2张对方任意位置的卡片",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "竞技类",
        energy = "75/55/55",
        subCard = "中卡😭/好卡😀/好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        10.0, 11.0, 12.0, 13.0, 14.0, 16.0, 20.0, 24.0,
                        32.0, 40.0, 60.0, 75.0, 90.0, 105.0, 120.0, 135.0,
                        150.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill.Unsupported

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "950",
            totalPrice = "1900",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611044", layer = "40"),
                TransferCertificatePiece(image = "x13612044", layer = "55"),
            ),
        ),
    )

    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "鸡丝银鱼汤", effect = "冷却时间减少1秒", image = "card_data_cookery_3_2"),
    )

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
