/*
 * Copyright (C) 2008-2026, Juick
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.juick.android.testing

import android.accounts.Account
import android.accounts.AccountManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.platform.app.InstrumentationRegistry
import com.juick.R
import com.juick.android.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain

class AuthenticatedMainScreenTest {

    private val composeTestRule = createAndroidComposeRule<MainActivity>()

    private val accountRule = object : ExternalResource() {
        override fun before() {
            val ctx = InstrumentationRegistry.getInstrumentation().targetContext
            val am = AccountManager.get(ctx)
            if (am.getAccountsByType(ctx.getString(R.string.applicationId)).isEmpty()) {
                account = Account("test", ctx.getString(R.string.applicationId))
                am.addAccountExplicitly(account, "test_hash", null)
            }
            InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(
                "pm grant ${ctx.packageName} android.permission.POST_NOTIFICATIONS"
            )
        }

        override fun after() {
            val ctx = InstrumentationRegistry.getInstrumentation().targetContext
            account?.let { AccountManager.get(ctx).removeAccountExplicitly(it) }
            account = null
        }
    }

    private var account: Account? = null

    @get:Rule
    val ruleChain: RuleChain = RuleChain.outerRule(accountRule).around(composeTestRule)

    @Test
    fun showsBottomNavigation_withThreeTabs() {
        val s = composeTestRule.activity
        composeTestRule.onNodeWithContentDescription(s.getString(R.string.Subscriptions)).assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription(s.getString(R.string.Discover)).assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription(s.getString(R.string.PMs)).assertIsDisplayed()
    }

    @Test
    fun showsSearchButton_inTopAppBar() {
        composeTestRule.onNodeWithContentDescription(
            composeTestRule.activity.getString(R.string.search)
        ).assertIsDisplayed()
    }
}
