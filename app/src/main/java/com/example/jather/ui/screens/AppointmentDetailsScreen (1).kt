
package com.example.jather.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.jather.data.AppointmentRepository
import com.example.jather.data.local.AppointmentEntity
import com.example.jather.navigation.SessionRole
import com.example.jather.ui.theme.JathrPrimary
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@Composable
fun AppointmentDetailsScreen(
 navController: NavController,
 id: String
) {
 val repository = AppointmentRepository
 val scope = rememberCoroutineScope()
 val uriHandler = LocalUriHandler.current
 val isSpecialist = SessionRole.isSpecialist

 val isLoaded by repository.isLoaded.collectAsState()

 val appointmentFlow = remember(id) {
  repository.observeAppointmentById(id)
 }

 val appointment by appointmentFlow.collectAsState(
  initial = null
 )

 val item = appointment

 var clientName by remember {
  mutableStateOf("عميل")
 }

 var showCancel by remember {
  mutableStateOf(false)
 }

 var showEdit by remember {
  mutableStateOf(false)
 }

 var showLink by remember {
  mutableStateOf(false)
 }

 var showComplete by remember {
  mutableStateOf(false)
 }

 var meetingLink by remember {
  mutableStateOf("")
 }

 var message by remember {
  mutableStateOf("")
 }

 var isSaving by remember {
  mutableStateOf(false)
 }

 LaunchedEffect(item?.clientId) {
  item?.let {
   clientName = repository.getClientName(
    it.clientId
   )
  }
 }

 fun performAction(
  successMessage: String,
  action: suspend () -> Boolean
 ) {
  if (isSaving) return

  isSaving = true

  scope.launch {
   try {
    message = if (action()) {
     successMessage
    } else {
     "تعذر تنفيذ العملية، يرجى المحاولة مرة أخرى"
    }
   } catch (e: CancellationException) {
    throw e
   } catch (e: Exception) {
    message = "حدث خطأ أثناء حفظ البيانات"
   } finally {
    isSaving = false
   }
  }
 }

 AppointmentUiPage(
  navController = navController,
  title = "تفاصيل الموعد",
  subtitle = "عرض وإدارة تفاصيل الجلسة"
 ) {

  if (!isLoaded) {
   AppointmentUiLoading()

  } else if (item == null) {
   AppointmentUiEmpty(
    "الموعد غير موجود أو غير متاح لهذا الحساب"
   )

  } else {

   AppointmentUiCard(
    title = "بيانات الموعد"
   ) {

    AppointmentUiInfo(
     label = "رقم الحجز",
     value = item.referenceNumber
    )

    AppointmentUiInfo(
     label = if (isSpecialist) {
      "العميل"
     } else {
      "الأخصائي"
     },
     value = if (isSpecialist) {
      clientName
     } else {
      item.specialistName
     }
    )

    AppointmentUiStatus(
     status = item.appointmentStatus
    )
   }

   AppointmentUiCard(
    title = "تاريخ ووقت الجلسة"
   ) {

    AppointmentUiInfo(
     label = "التاريخ",
     value = item.appointmentDate
    )

    AppointmentUiInfo(
     label = "الوقت",
     value = item.appointmentTime
    )

    AppointmentUiInfo(
     label = "نوع الجلسة",
     value = item.sessionType
    )
   }

   AppointmentUiCard(
    title = "تفاصيل الدفع"
   ) {

    AppointmentUiInfo(
     label = "سعر الجلسة",
     value = String.format(
      Locale.US,
      "%.2f ر.س",
      item.price
     )
    )

    AppointmentUiInfo(
     label = "الضريبة",
     value = String.format(
      Locale.US,
      "%.2f ر.س",
      item.vat
     )
    )

    AppointmentUiInfo(
     label = "الإجمالي",
     value = String.format(
      Locale.US,
      "%.2f ر.س",
      item.totalPrice
     )
    )

    AppointmentUiInfo(
     label = "حالة الدفع",
     value = appointmentPaymentLabel(
      item.paymentStatus
     )
    )
   }

   if (item.notes.isNotBlank()) {
    AppointmentUiCard(
     title = "ملاحظات الحجز"
    ) {
     Text(
      text = item.notes,
      color = AppointmentUiDark
     )
    }
   }

   if (item.appointmentStatus == "CONFIRMED") {

    AppointmentUiCard(
     title = "رابط الجلسة"
    ) {

     if (item.meetingLink.isBlank()) {

      Text(
       text = "لم يُضف رابط الجلسة بعد",
       color = AppointmentUiMuted
      )

     } else {

      Text(
       text = item.meetingLink,
       color = JathrPrimary
      )

      AppointmentUiButton(
       label = "فتح رابط الجلسة"
      ) {
       try {
        val uri = android.net.Uri.parse(
         item.meetingLink
        )

        if (
         uri.scheme == "https" &&
         !uri.host.isNullOrBlank()
        ) {
         uriHandler.openUri(
          item.meetingLink
         )
        } else {
         message = "رابط الجلسة غير صالح"
        }
       } catch (e: Exception) {
        message = "تعذر فتح رابط الجلسة"
       }
      }
     }

     // Only specialists can add or edit the link
     if (isSpecialist) {

      OutlinedButton(
       onClick = {
        meetingLink = item.meetingLink
        showLink = true
       },
       enabled = !isSaving,
       modifier = Modifier.fillMaxWidth()
      ) {
       Text(
        if (item.meetingLink.isBlank()) {
         "إضافة رابط الجلسة"
        } else {
         "تعديل رابط الجلسة"
        }
       )
      }
     }
    }

    Row(
     modifier = Modifier.fillMaxWidth(),
     horizontalArrangement =
      Arrangement.spacedBy(10.dp)
    ) {

     OutlinedButton(
      onClick = { showEdit = true },
      enabled = !isSaving,
      modifier = Modifier.weight(1f)
     ) {
      Text("تعديل الموعد")
     }

     OutlinedButton(
      onClick = { showCancel = true },
      enabled = !isSaving,
      modifier = Modifier.weight(1f)
     ) {
      Text(
       text = "إلغاء الموعد",
       color = AppointmentUiDanger
      )
     }
    }

    if (isSpecialist) {
     AppointmentUiButton(
      label = "تحديد الجلسة كمكتملة",
      enabled = !isSaving
     ) {
      showComplete = true
     }
    }
   }

   if (item.appointmentStatus == "COMPLETED") {

    AppointmentUiCard(
     title = "الجلسة المكتملة"
    ) {

     Text(
      text = "تم إكمال الجلسة",
      color = AppointmentUiGreen
     )

     if (isSpecialist) {

      AppointmentUiButton(
       label = if (
        item.sessionSummary.isBlank()
       ) {
        "كتابة ملخص الجلسة"
       } else {
        "تعديل ملخص الجلسة"
       }
      ) {
       navController.navigate(
        "shared_session_summary/${item.id}"
       )
      }

      AppointmentUiInfo(
       label = "تقييم العميل",
       value = item.rating?.let {
        "$it / 5"
       } ?: "لم يتم التقييم بعد"
      )

      if (item.ratingComment.isNotBlank()) {
       Text(
        text = item.ratingComment,
        color = AppointmentUiDark
       )
      }

     } else {

      AppointmentUiButton(
       label = if (item.rating == null) {
        "تقييم الجلسة"
       } else {
        "عرض وتعديل التقييم"
       }
      ) {
       navController.navigate(
        "shared_session_rating/${item.id}"
       )
      }

      if (item.sessionSummary.isNotBlank()) {

       OutlinedButton(
        onClick = {
         navController.navigate(
          "shared_session_summary/${item.id}"
         )
        },
        modifier = Modifier.fillMaxWidth()
       ) {
        Text("عرض ملخص الجلسة")
       }

      } else {

       Text(
        text = "لم يُضف ملخص الجلسة بعد",
        color = AppointmentUiMuted
       )
      }
     }
    }
   }

   if (item.appointmentStatus == "CANCELLED") {

    AppointmentUiCard(
     title = "الموعد الملغي"
    ) {
     Text(
      text = "تم إلغاء هذا الموعد",
      color = AppointmentUiDanger
     )
    }
   }

   if (isSaving) {
    AppointmentUiLoading()
   }
  }
 }

 // Cancel appointment dialog
 if (showCancel && item != null) {

  AlertDialog(
   onDismissRequest = {
    showCancel = false
   },
   title = {
    Text("تأكيد إلغاء الموعد")
   },
   text = {
    Text(
     "هل أنت متأكد من إلغاء هذا الموعد؟ لا يؤدي الإلغاء إلى استرداد المبلغ تلقائيًا."
    )
   },
   confirmButton = {

    TextButton(
     onClick = {
      showCancel = false

      performAction(
       "تم إلغاء الموعد بنجاح"
      ) {
       repository.cancelAppointment(
        item.id
       )
      }
     }
    ) {
     Text(
      text = "تأكيد الإلغاء",
      color = AppointmentUiDanger
     )
    }
   },
   dismissButton = {

    TextButton(
     onClick = {
      showCancel = false
     }
    ) {
     Text("رجوع")
    }
   }
  )
 }

 // Complete appointment dialog
 if (showComplete && item != null && isSpecialist) {

  AlertDialog(
   onDismissRequest = {
    showComplete = false
   },
   title = {
    Text("إكمال الجلسة")
   },
   text = {
    Text(
     "هل انتهت الجلسة؟ بعد التأكيد يمكن إضافة الملخص وتقييم الجلسة."
    )
   },
   confirmButton = {

    TextButton(
     onClick = {
      showComplete = false

      performAction(
       "تم تحديد الجلسة كمكتملة"
      ) {
       repository.completeAppointment(
        item.id
       )
      }
     }
    ) {
     Text("تأكيد")
    }
   },
   dismissButton = {

    TextButton(
     onClick = {
      showComplete = false
     }
    ) {
     Text("رجوع")
    }
   }
  )
 }

 // Add or edit meeting link
 if (showLink && item != null && isSpecialist) {

  val uri = android.net.Uri.parse(
   meetingLink.trim()
  )

  val validLink =
   uri.scheme == "https" &&
           !uri.host.isNullOrBlank()

  AlertDialog(
   onDismissRequest = {
    showLink = false
   },
   title = {
    Text("رابط الجلسة")
   },
   text = {

    Column(
     verticalArrangement =
      Arrangement.spacedBy(10.dp)
    ) {

     Text(
      "أدخل رابط الاجتماع لمشاركته مع العميل"
     )

     OutlinedTextField(
      value = meetingLink,
      onValueChange = {
       meetingLink = it
      },
      label = {
       Text("رابط الجلسة")
      },
      placeholder = {
       Text("https://zoom.us/...")
      },
      singleLine = true,
      modifier = Modifier.fillMaxWidth()
     )

     if (
      meetingLink.isNotBlank() &&
      !validLink
     ) {
      Text(
       text = "أدخل رابط HTTPS صالحًا",
       color = AppointmentUiDanger
      )
     }
    }
   },
   confirmButton = {

    TextButton(
     enabled = validLink,
     onClick = {
      showLink = false

      performAction(
       "تم حفظ رابط الجلسة"
      ) {
       repository.updateMeetingLink(
        id = item.id,
        link = meetingLink
       )
      }
     }
    ) {
     Text("حفظ")
    }
   },
   dismissButton = {

    TextButton(
     onClick = {
      showLink = false
     }
    ) {
     Text("إلغاء")
    }
   }
  )
 }

 // Edit appointment dialog
 if (showEdit && item != null) {

  AppointmentRoomEditDialog(
   item = item,
   onDismiss = {
    showEdit = false
   },
   onSave = { date, time ->

    showEdit = false

    performAction(
     "تم تعديل الموعد بنجاح"
    ) {
     repository.rescheduleAppointment(
      id = item.id,
      date = date,
      time = time
     )
    }
   }
  )
 }

 // Operation feedback
 if (message.isNotBlank()) {

  AlertDialog(
   onDismissRequest = {
    message = ""
   },
   title = {
    Text("تنبيه")
   },
   text = {
    Text(message)
   },
   confirmButton = {

    TextButton(
     onClick = {
      message = ""
     }
    ) {
     Text("حسنًا")
    }
   }
  )
 }
}

// Arabic date formatting without java.time
private fun roomAppointmentDate(
 calendar: Calendar
): String {

 val days = listOf(
  "الأحد",
  "الاثنين",
  "الثلاثاء",
  "الأربعاء",
  "الخميس",
  "الجمعة",
  "السبت"
 )

 val months = listOf(
  "يناير",
  "فبراير",
  "مارس",
  "أبريل",
  "مايو",
  "يونيو",
  "يوليو",
  "أغسطس",
  "سبتمبر",
  "أكتوبر",
  "نوفمبر",
  "ديسمبر"
 )

 val dayName = days[
  calendar.get(Calendar.DAY_OF_WEEK) - 1
 ]

 val day = calendar.get(
  Calendar.DAY_OF_MONTH
 )

 val month = months[
  calendar.get(Calendar.MONTH)
 ]

 val year = calendar.get(
  Calendar.YEAR
 )

 return "$dayName، $day $month $year"
}

// Arabic time formatting
private fun roomAppointmentTime(
 minutes: Int
): String {

 val hour = minutes / 60
 val minute = minutes % 60

 val displayHour = if (hour % 12 == 0) {
  12
 } else {
  hour % 12
 }

 val period = if (hour < 12) {
  "صباحًا"
 } else {
  "مساءً"
 }

 return String.format(
  Locale.US,
  "%02d:%02d %s",
  displayHour,
  minute,
  period
 )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppointmentRoomEditDialog(
 item: AppointmentEntity,
 onDismiss: () -> Unit,
 onSave: (String, String) -> Unit
) {

 var selectedDate by remember(item.id) {
  mutableStateOf<Calendar?>(null)
 }

 var selectedMinutes by remember(item.id) {
  mutableStateOf<Int?>(null)
 }

 var showCalendar by remember {
  mutableStateOf(false)
 }

 var showTimes by remember {
  mutableStateOf(false)
 }

 val availableTimes = remember {
  (8 * 60..22 * 60 step 20).toList()
 }

 val selectedDateText = selectedDate?.let {
  roomAppointmentDate(it)
 }

 val selectedTimeText = selectedMinutes?.let {
  roomAppointmentTime(it)
 }

 val validSelection = selectedDate?.let { date ->

  selectedMinutes?.let { minutes ->

   val candidate = Calendar.getInstance().apply {

    clear()

    set(
     date.get(Calendar.YEAR),
     date.get(Calendar.MONTH),
     date.get(Calendar.DAY_OF_MONTH),
     minutes / 60,
     minutes % 60,
     0
    )
   }

   candidate.timeInMillis >
           System.currentTimeMillis() &&
           candidate.get(Calendar.DAY_OF_WEEK) !=
           Calendar.FRIDAY &&
           candidate.get(Calendar.DAY_OF_WEEK) !=
           Calendar.SATURDAY

  } ?: false

 } ?: false

 AlertDialog(
  onDismissRequest = onDismiss,
  title = {
   Text("تعديل الموعد")
  },
  text = {

   Column(
    verticalArrangement =
     Arrangement.spacedBy(12.dp)
   ) {

    Text(
     "الموعد الحالي: ${item.appointmentDate}"
    )

    Text(
     "الوقت الحالي: ${item.appointmentTime}"
    )

    HorizontalDivider()

    Text(
     "اختر التاريخ والوقت الجديدين"
    )

    OutlinedButton(
     onClick = {
      showCalendar = true
     },
     modifier = Modifier.fillMaxWidth()
    ) {
     Text(
      selectedDateText ?: "اختيار التاريخ"
     )
    }

    OutlinedButton(
     onClick = {
      showTimes = true
     },
     modifier = Modifier.fillMaxWidth()
    ) {
     Text(
      selectedTimeText ?: "اختيار الوقت"
     )
    }

    Text(
     text = "الأيام: الأحد إلى الخميس",
     color = AppointmentUiMuted
    )

    Text(
     text = "الأوقات: 8 صباحًا إلى 10 مساءً",
     color = AppointmentUiMuted
    )

    if (
     selectedDate != null &&
     selectedMinutes != null &&
     !validSelection
    ) {
     Text(
      text = "يرجى اختيار موعد مستقبلي صالح",
      color = AppointmentUiDanger
     )
    }
   }
  },
  confirmButton = {

   TextButton(
    enabled = validSelection,
    onClick = {

     val date = selectedDateText
     val time = selectedTimeText

     if (date != null && time != null) {
      onSave(date, time)
     }
    }
   ) {
    Text("حفظ التعديل")
   }
  },
  dismissButton = {

   TextButton(
    onClick = onDismiss
   ) {
    Text("إلغاء")
   }
  }
 )

 if (showCalendar) {

  val utc = TimeZone.getTimeZone("UTC")

  val today = Calendar.getInstance()

  val todayUtc = Calendar.getInstance(utc).apply {

   clear()

   set(
    today.get(Calendar.YEAR),
    today.get(Calendar.MONTH),
    today.get(Calendar.DAY_OF_MONTH),
    0,
    0,
    0
   )
  }.timeInMillis

  val datePickerState = rememberDatePickerState(
   selectableDates = object : SelectableDates {

    override fun isSelectableDate(
     utcTimeMillis: Long
    ): Boolean {

     val calendar =
      Calendar.getInstance(utc).apply {
       timeInMillis = utcTimeMillis
      }

     val day = calendar.get(
      Calendar.DAY_OF_WEEK
     )

     return utcTimeMillis >= todayUtc &&
             day != Calendar.FRIDAY &&
             day != Calendar.SATURDAY
    }
   }
  )

  DatePickerDialog(
   onDismissRequest = {
    showCalendar = false
   },
   confirmButton = {

    TextButton(
     enabled =
      datePickerState.selectedDateMillis != null,
     onClick = {

      datePickerState.selectedDateMillis
       ?.let { millis ->

        selectedDate =
         Calendar.getInstance(utc)
          .apply {
           timeInMillis = millis
          }
       }

      showCalendar = false
     }
    ) {
     Text("اختيار")
    }
   },
   dismissButton = {

    TextButton(
     onClick = {
      showCalendar = false
     }
    ) {
     Text("إلغاء")
    }
   }
  ) {
   DatePicker(
    state = datePickerState
   )
  }
 }

 if (showTimes) {

  AlertDialog(
   onDismissRequest = {
    showTimes = false
   },
   title = {
    Text("اختيار الوقت")
   },
   text = {

    Column(
     modifier = Modifier
      .heightIn(max = 340.dp)
      .verticalScroll(
       rememberScrollState()
      )
    ) {

     availableTimes.forEach { minutes ->

      TextButton(
       onClick = {
        selectedMinutes = minutes
        showTimes = false
       },
       modifier = Modifier.fillMaxWidth()
      ) {
       Text(
        roomAppointmentTime(minutes)
       )
      }
     }
    }
   },
   confirmButton = {

    TextButton(
     onClick = {
      showTimes = false
     }
    ) {
     Text("إغلاق")
    }
   }
  )
 }
}
