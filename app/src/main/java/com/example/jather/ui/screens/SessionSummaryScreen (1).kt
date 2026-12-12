
package com.example.jather.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.jather.data.AppointmentRepository
import com.example.jather.navigation.SessionRole
import com.example.jather.navigation.Screen
import com.example.jather.ui.theme.JathrPrimary
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

@Composable
fun SessionSummaryScreen(
 navController: NavController,
 id: String
) {

 val repository = AppointmentRepository
 val scope = rememberCoroutineScope()
 val isSpecialist = SessionRole.isSpecialist

 val isLoaded by repository.isLoaded.collectAsState()

 val appointmentFlow = remember(id) {
  repository.observeAppointmentById(id)
 }

 val appointment by appointmentFlow.collectAsState(
  initial = null
 )

 val item = appointment

 var clientName by remember(id) {
  mutableStateOf("عميل")
 }

 var notes by remember(id) {
  mutableStateOf("")
 }

 var recommendations by remember(id) {
  mutableStateOf("")
 }

 var isEditing by remember(id) {
  mutableStateOf(false)
 }

 var isSaving by remember(id) {
  mutableStateOf(false)
 }

 var message by remember(id) {
  mutableStateOf("")
 }

 var isSuccess by remember(id) {
  mutableStateOf(false)
 }

 // Retrieve client name
 LaunchedEffect(item?.clientId) {

  item?.let {

   clientName = repository.getClientName(
    it.clientId
   )
  }
 }

 // Load previously saved session summary
 LaunchedEffect(
  item?.id,
  item?.sessionSummary,
  item?.sessionRecommendations
 ) {

  if (item != null) {

   notes = item.sessionSummary

   recommendations =
    item.sessionRecommendations

   isEditing =
    isSpecialist &&
            item.sessionSummary.isBlank()
  }
 }

 AppointmentUiPage(
  navController = navController,
  title = "ملخص الجلسة",
  subtitle = if (isSpecialist) {
   "توثيق ملاحظات الجلسة والتوصيات"
  } else {
   "اطلع على ملخص جلستك وتوصيات الأخصائي"
  }
 ) {

  if (!isLoaded) {

   AppointmentUiLoading()

  } else if (item == null) {

   AppointmentUiEmpty(
    "الجلسة غير موجودة أو غير متاحة لهذا الحساب"
   )

  } else if (
   item.appointmentStatus != "COMPLETED"
  ) {

   AppointmentUiEmpty(
    "ملخص الجلسة متاح بعد اكتمالها فقط"
   )

  } else {

   // Session information
   AppointmentUiCard(
    title = "بيانات الجلسة"
   ) {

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

    AppointmentUiInfo(
     label = "رقم الحجز",
     value = item.referenceNumber
    )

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

    AppointmentUiStatus(
     status = item.appointmentStatus
    )
   }

   if (
    !isSpecialist &&
    item.sessionSummary.isBlank()
   ) {

    AppointmentUiEmpty(
     "لم يُضف الأخصائي ملخص الجلسة بعد"
    )

   } else {

    // Session notes
    AppointmentUiCard(
     title = "ملاحظات الجلسة"
    ) {

     if (isSpecialist && isEditing) {

      OutlinedTextField(
       value = notes,
       onValueChange = {
        notes = it
        message = ""
       },
       enabled = !isSaving,
       label = {
        Text("ملاحظات الأخصائي")
       },
       placeholder = {
        Text(
         "اكتب ملخص الجلسة وأهم النقاط التي تمت مناقشتها"
        )
       },
       modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 150.dp),
       minLines = 5,
       colors =
        OutlinedTextFieldDefaults.colors(
         focusedBorderColor =
          JathrPrimary,
         unfocusedBorderColor =
          AppointmentUiBorder,
         focusedLabelColor =
          JathrPrimary
        )
      )

      Text(
       text = "ملاحظات الجلسة مطلوبة",
       color = AppointmentUiMuted,
       fontSize = 12.sp
      )

     } else {

      Text(
       text = notes.ifBlank {
        "لا توجد ملاحظات"
       },
       color = AppointmentUiDark,
       fontSize = 14.sp,
       lineHeight = 23.sp
      )
     }
    }

    // Session recommendations
    AppointmentUiCard(
     title = "التوصيات"
    ) {

     if (isSpecialist && isEditing) {

      OutlinedTextField(
       value = recommendations,
       onValueChange = {
        recommendations = it
        message = ""
       },
       enabled = !isSaving,
       label = {
        Text("توصيات الأخصائي")
       },
       placeholder = {
        Text(
         "اكتب التوصيات والإرشادات للعميل"
        )
       },
       modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 130.dp),
       minLines = 4,
       colors =
        OutlinedTextFieldDefaults.colors(
         focusedBorderColor =
          JathrPrimary,
         unfocusedBorderColor =
          AppointmentUiBorder,
         focusedLabelColor =
          JathrPrimary
        )
      )

      Text(
       text = "التوصيات اختيارية",
       color = AppointmentUiMuted,
       fontSize = 12.sp
      )

     } else {

      Text(
       text = recommendations.ifBlank {
        "لا توجد توصيات إضافية"
       },
       color = AppointmentUiDark,
       fontSize = 14.sp,
       lineHeight = 23.sp
      )
     }
    }

    // Session status
    AppointmentUiCard(
     title = "حالة الجلسة"
    ) {

     AppointmentUiStatus(
      status = item.appointmentStatus
     )

     Text(
      text = "تم إكمال الجلسة",
      color = AppointmentUiGreen,
      fontSize = 13.sp
     )
    }
   }

   // Feedback message
   if (message.isNotBlank()) {

    Text(
     text = message,
     color = if (isSuccess) {
      AppointmentUiGreen
     } else {
      AppointmentUiDanger
     },
     modifier = Modifier.fillMaxWidth(),
     textAlign = TextAlign.Center,
     fontWeight = FontWeight.Medium
    )
   }

   // Only specialists can save or edit summaries
   if (isSpecialist) {

    if (isEditing) {

     AppointmentUiButton(
      label = if (isSaving) {
       "جاري الحفظ..."
      } else if (
       item.sessionSummary.isBlank()
      ) {
       "حفظ الملخص"
      } else {
       "حفظ التعديلات"
      },
      enabled =
       notes.isNotBlank() &&
               !isSaving
     ) {

      isSaving = true
      message = ""

      scope.launch {

       try {

        val saved =
         repository.saveSessionSummary(
          id = item.id,
          summary = notes,
          recommendations =
           recommendations
         )

        if (saved) {

         isEditing = false
         isSuccess = true

         message =
          "تم حفظ ملخص الجلسة بنجاح"

        } else {

         isSuccess = false

         message =
          "تعذر حفظ الملخص، يرجى المحاولة مرة أخرى"
        }

       } catch (
        e: CancellationException
       ) {

        throw e

       } catch (e: Exception) {

        isSuccess = false

        message =
         "حدث خطأ أثناء حفظ الملخص"

       } finally {

        isSaving = false
       }
      }
     }

     // Cancel editing an existing summary
     if (
      item.sessionSummary.isNotBlank()
     ) {

      OutlinedButton(
       onClick = {

        notes =
         item.sessionSummary

        recommendations =
         item.sessionRecommendations

        isEditing = false
        message = ""
       },
       enabled = !isSaving,
       modifier = Modifier.fillMaxWidth()
      ) {

       Text("إلغاء التعديل")
      }
     }

    } else if (
     item.sessionSummary.isNotBlank()
    ) {

     Text(
      text = "ملخص الجلسة محفوظ ومتاح للعميل",
      color = AppointmentUiGreen,
      modifier = Modifier.fillMaxWidth(),
      textAlign = TextAlign.Center
     )

     OutlinedButton(
      onClick = {
       isEditing = true
       message = ""
      },
      modifier = Modifier.fillMaxWidth()
     ) {

      Text(
       text = "تعديل الملخص",
       color = JathrPrimary
      )
     }
    }
   }

   if (isSaving) {

    AppointmentUiLoading()
   }

   OutlinedButton(
    onClick = {

     navController.navigate(
      Screen.Home.route
     ) {
      launchSingleTop = true
     }
    },
    modifier = Modifier.fillMaxWidth()
   ) {

    Text(
     text = "العودة للصفحة الرئيسية",
     color = JathrPrimary
    )
   }
  }
 }
}
