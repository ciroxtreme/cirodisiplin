package com.example

import android.content.Context
import androidx.activity.viewModels
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.GameHabitViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("CiroDisiplin", appName)
  }

  @Test
  fun `switch tabs test`() {
    ActivityScenario.launch(MainActivity::class.java).use { scenario ->
      scenario.onActivity { activity ->
        assertNotNull(activity)
        val vm = activity.viewModels<GameHabitViewModel>().value
        vm.setCurrentTab(AppTab.STATS)
        vm.setCurrentTab(AppTab.CHECKLIST)
        vm.setCurrentTab(AppTab.MANAGE)
        vm.setCurrentTab(AppTab.MATCHES)
      }
    }
  }
}
