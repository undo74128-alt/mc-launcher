package com.dola.mcandroidlauncher.data.repository

import android.content.Context
import com.dola.mcandroidlauncher.data.model.Account
import com.dola.mcandroidlauncher.data.model.AccountType
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.UUID

class AccountRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("accounts", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun load(): List<Account> {
        val raw = prefs.getString(KEY_ACCOUNTS, null) ?: return emptyList()
        val type = object : TypeToken<List<Account>>() {}.type
        return runCatching { gson.fromJson<List<Account>>(raw, type) }.getOrDefault(emptyList())
    }

    fun save(accounts: List<Account>) {
        prefs.edit().putString(KEY_ACCOUNTS, gson.toJson(accounts)).apply()
    }

    fun addOfflineAccount(username: String): Account {
        val normalized = username.trim()
        val offlineId = UUID.nameUUIDFromBytes("OfflinePlayer:$normalized".toByteArray(Charsets.UTF_8)).toString()
        val account = Account(
            id = UUID.randomUUID().toString(),
            username = normalized,
            type = AccountType.OFFLINE,
            accessToken = offlineId,
            selected = true
        )
        val updated = load().map { it.copy(selected = false) } + account
        save(updated)
        return account
    }

    fun select(id: String) {
        save(load().map { it.copy(selected = it.id == id) })
    }

    fun delete(id: String) {
        val remaining = load().filterNot { it.id == id }.mapIndexed { index, account ->
            account.copy(selected = index == 0)
        }
        save(remaining)
    }

    companion object {
        private const val KEY_ACCOUNTS = "accounts_json"
    }
}
