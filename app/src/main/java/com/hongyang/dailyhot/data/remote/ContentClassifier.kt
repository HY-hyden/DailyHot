package com.hongyang.dailyhot.data.remote

object ContentClassifier {
    private val entertainmentKeywords = listOf(
        "明星", "艺人", "演员", "歌手", "偶像", "爱豆", "粉丝", "综艺", "电视剧",
        "电影", "红毯", "演唱会", "剧组", "票房", "导演", "恋情", "分手", "离婚",
        "结婚", "官宣", "造型", "首映", "选秀", "出道", "塌房", "短剧", "八卦"
    )

    private val relevanceGroups = listOf(
        "考公/时政" to listOf("总书记", "国务院", "外交部", "政策", "政府", "中央", "纪委", "监委", "就业", "民生", "经济", "金融", "市场", "消费", "军方"),
        "考研/教育" to listOf("教育", "教师", "考试", "考研", "高考", "学校", "大学", "学习", "轮岗"),
        "AI/科技" to listOf("AI", "人工智能", "芯片", "机器人", "大模型", "DeepSeek", "OpenAI", "ChatGPT", "英伟达", "科技"),
        "学习/知识管理" to listOf("学习", "知识", "笔记", "阅读", "读书", "Obsidian", "方法", "思维"),
        "游戏" to listOf("游戏", "手游", "端游", "主机", "Steam", "PS5", "Switch", "Xbox", "电竞", "版本更新", "新皮肤", "攻略", "抽卡"),
        "效率/工具" to listOf("工具", "效率", "软件", "App", "手机", "电脑", "办公")
    )

    fun isEntertainment(title: String): Boolean {
        val value = title.lowercase()
        return entertainmentKeywords.any { value.contains(it.lowercase()) }
    }

    fun relevanceTags(title: String): List<String> {
        val value = title.lowercase()
        return relevanceGroups.mapNotNull { (label, keywords) ->
            label.takeIf { keywords.any { keyword -> value.contains(keyword.lowercase()) } }
        }
    }
}