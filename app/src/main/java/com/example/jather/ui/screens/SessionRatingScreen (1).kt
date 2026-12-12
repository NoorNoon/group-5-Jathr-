
package com.example.jather.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
fun SessionRatingScreen(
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

 var stars by remember(id) {
  mutableIntStateOf(0)
 }

 var comment by remember(id) {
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

 // Load previously saved rating
 LaunchedEffect(
  item?.id,
  item?.rating,
  item?.ratingComment
 ) {

  if (item != null) {

   stars = item.rating ?: 0
   comment = item.ratingComment

   isEditing =
    item.rating == null && !isSpecialist
  }
 }

 AppointmentUiPage(
  navController = navController,
  title = "تقييم الجلسة",
  subtitle = if (isSpecialist) {
   "الاطلاع على تقييم العميل"
  } else {
   "شاركنا تجربتك مع الأخصائي"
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
    "التقييم متاح بعد اكتمال الجلسة فقط"
   )

  } else {

   // Session information
   AppointmentUiCard(
    title = "بيانات الجلسة المكتملة"
   ) {

    AppointmentUiInfo(
     label = "الأخصائي",
     value = item.specialistName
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

    AppointmentUiStatus(
     status = item.appointmentStatus
    )
   }

   // Star rating
   AppointmentUiCard(
    title = "تقييم من خمس نجوم"
   ) {

    Row(
     modifier = Modifier.fillMaxWidth(),
     horizontalArrangement =
      Arrangement.Center
    ) {

     (1..5).forEach { number ->

      Text(
       text = if (number <= stars) {
        "★"
       } else {
        "☆"
       },
       fontSize = 38.sp,
       color = Color(0xFFE0A04A),
       modifier = Modifier
        .clickable(
         enabled =
          !isSpecialist &&
                  isEditing &&
                  !isSaving
        ) {
         stars = number
         message = ""
        }
        .padding(horizontal = 3.dp)
      )
     }
    }

    Text(
     text = when {

      stars == 0 && isSpecialist ->
       "لم يقيّم العميل الجلسة بعد"

      stars == 0 ->
       "اختاري تقييمك"

      isSpecialist ->
       "تقييم العميل: $stars من 5"

      else ->
       "تقييمك: $stars من 5"
     },
     modifier = Modifier.fillMaxWidth(),
     textAlign = TextAlign.Center,
     color = AppointmentUiDark,
     fontWeight = FontWeight.Medium,
     fontSize = 14.sp
    )
   }

   // Optional rating comment
   AppointmentUiCard(
    title = if (isSpecialist) {
     "تعليق العميل"
    } else {
     "تعليق اختياري"
    }
   ) {

    if (isSpecialist || !isEditing) {

     Text(
      text = comment.ifBlank {
       "لا يوجد تعليق"
      },
      color = AppointmentUiMuted,
      fontSize = 14.sp
     )

    } else {

     OutlinedTextField(
      value = comment,
      onValueChange = {
       comment = it
       message = ""
      },
      enabled = !isSaving,
      label = {
       Text("اكتبي تعليقك")
      },
      placeholder = {
       Text("كيف كانت تجربتك؟")
      },
      modifier = Modifier
       .fillMaxWidth()
       .height(130.dp),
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

   // Only clients can submit or edit ratings
   if (!isSpecialist) {

    if (isEditing) {

     AppointmentUiButton(
      label = if (isSaving) {
       "جاري الحفظ..."
      } else if (item.rating == null) {
       "إرسال التقييم"
      } else {
       "حفظ التعديلات"
      },
      enabled =
       stars in 1..5 && !isSaving
     ) {

      isSaving = true
      message = ""

      scope.launch {

       try {

        val saved =
         repository.saveRating(
          id = item.id,
          rating = stars,
          comment = comment
         )

        if (saved) {

         isEditing = false
         isSuccess = true

         message =
          "تم حفظ التقييم بنجاح، شكرًا لك!"

        } else {

         isSuccess = false

         message =
          "تعذر حفظ التقييم، يرجى المحاولة مرة أخرى"
        }

       } catch (
        e: CancellationException
       ) {

        throw e

       } catch (e: Exception) {

        isSuccess = false

        message =
         "حدث خطأ أثناء حفظ التقييم"

       } finally {

        isSaving = false
       }
      }
     }

     // Cancel editing an existing rating
     if (item.rating != null) {

      OutlinedButton(
       onClick = {

        stars = item.rating ?: 0
        comment = item.ratingComment
        isEditing = false
        message = ""
       },
       enabled = !isSaving,
       modifier = Modifier.fillMaxWidth()
      ) {
       Text("إلغاء التعديل")
      }
     }

    } else if (item.rating != null) {

     Text(
      text = "تم حفظ تقييمك لهذه الجلسة",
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
       text = "تعديل التقييم",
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
