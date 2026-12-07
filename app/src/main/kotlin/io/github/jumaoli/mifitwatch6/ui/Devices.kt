package io.github.jumaoli.mifitwatch6.ui

import android.content.Context
import org.json.JSONArray

/**
 * @param pdId 小米运动健康产品注册表里的 pd_id；0 表示只在官方文档接口里出现、
 *             App 里没有产品配置（这种只能当「源」，当目标没有意义）。
 * @param kind watch / band / unknown
 * @param aliasOf 别名归属的主型号
 */
data class Device(
    val model: String,
    val name: String,
    val pdId: Int,
    val kind: String = "",
    val aliasOf: String = "",
    val env: String = "",
    /** 分组：reg=产品注册表 doc=官方文档 switch=切换环境后新增 */
    val group: String = "",
)

object Devices {
    fun load(ctx: Context): List<Device> = runCatching {
        val text = ctx.assets.open("devices.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(text)
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val model = o.optString("model")
                if (model.isEmpty()) continue
                add(
                    Device(
                        model = model,
                        name = o.optString("name", model),
                        pdId = o.optInt("pd_id", 0),
                        kind = o.optString("kind", ""),
                        aliasOf = o.optString("alias_of", ""),
                        env = o.optString("env", ""),
                        group = o.optString("group", ""),
                    )
                )
            }
        }
    }.getOrDefault(emptyList())
}
