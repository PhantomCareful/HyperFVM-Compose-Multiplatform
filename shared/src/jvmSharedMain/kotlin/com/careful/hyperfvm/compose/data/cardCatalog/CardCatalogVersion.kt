package com.careful.hyperfvm.compose.data.cardCatalog

/**
 * 防御卡数据库的「当前版本」，显示在目录页概览大卡的「当前版本」一栏。
 *
 * 卡表更新时同步修改这里。这个值是整套卡表的版本口径，跟数据一起变动，
 * 所以单独成文件存放，方便查找和修改。
 */
internal const val CardCatalogDataVersion = "20261203"
