package com.ogabek17.lucyapp

import java.util.ArrayDeque

object NotificationBuffer {
    private val items = ArrayDeque<Pair<String, String>>(20)

    fun push(source: String, title: String?, text: String?) {
        val body = text?.trim().orEmpty()
        if (body.isEmpty()) return
        val sender = title?.trim().takeUnless { it.isNullOrEmpty() } ?: source
        if (items.size >= 20) items.removeFirst()
        items.addLast(source to "$source — $sender: $body")
    }

    fun lastSummary(): String = items.lastOrNull()?.second.orEmpty()

    fun lastByPackage(packageName: String): String =
        items.lastOrNull { it.first == packageName }?.second.orEmpty()
}
