package com.funhouse.shared.common.utils

import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSCalendarUnitMinute
import platform.Foundation.NSDate

actual fun getCurrentTime(): Pair<Int, Int> {
    val c = NSCalendar.currentCalendar.components(NSCalendarUnitHour or NSCalendarUnitMinute, fromDate = NSDate())
    return c.hour.toInt() to c.minute.toInt()
}
