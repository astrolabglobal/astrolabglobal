package com.example.ui.components

import android.net.Uri
import android.widget.MediaController
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.astrology.VastuWorkVideo
import java.io.File

/**
 * Homepage box placed directly after the "But Remember" card:
 * Heading: "Don't Take Fate Part of Your Life Casually — Consider Seriously"
 * Contains Example 1 (Campus Placement), Example 2 (Moon & Mind), and Example 3 (Case Study).
 */
@Composable
fun FateMattersSeriouslyCard(
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("fate_matters_seriously_card"),
    shape = RoundedCornerShape(22.dp),
    color = VividDarkRedStyle.DeepCrimson,
    border = BorderStroke(1.6.dp, Color.White.copy(alpha = 0.82f)),
    shadowElevation = 5.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      RedOnWhiteHeadingBox(
        titleEn = "Don't Take Fate Part of Your Life Casually — Consider Seriously",
        titleHi = "अपने जीवन के भाग्य वाले हिस्से को हल्के में न लें — इसे गंभीरता से विचार करें",
        leadingContent = {
          Box(
            modifier = Modifier
              .size(34.dp)
              .clip(CircleShape)
              .background(VividDarkRedStyle.DeepCrimson),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Default.AutoAwesome,
              contentDescription = "Fate Matters Seriously",
              tint = Color.White,
              modifier = Modifier.size(19.dp),
            )
          }
        },
      )

      FateExampleItem(
        accentColor = VividDarkRedStyle.DeepIndigo,
        icon = Icons.Default.School,
        titleEn = "Example 1 · Hard Work vs. Luck (Campus Placement)",
        titleHi = "उदाहरण 1 · मेहनत बनाम भाग्य (कैंपस प्लेसमेंट)",
        bodyEn = "Suppose in a reputed college, every future software engineer got admitted with hard work. In the last semester, companies come to hire software engineers — say from 700 students, the requirement is only 3–4 students. All 700 are hard workers, yet only 3 are selected among them. Now my question to you: here, does luck matter or not? You can counter that they were more confident and intelligent. You know, in astrology, confidence comes from Mars and intelligence comes from Mercury. From my point of view, in those 3 students, Mercury, Mars, and the 9th house (house of luck) are more dominant compared to the others.",
        bodyHi = "मान लीजिए किसी प्रतिष्ठित कॉलेज में हर भावी सॉफ्टवेयर इंजीनियर कड़ी मेहनत से एडमिशन लेता है। अंतिम सेमेस्टर में कंपनियाँ हायरिंग के लिए आती हैं — मान लीजिए 700 छात्रों में से केवल 3–4 छात्रों की आवश्यकता है। सभी 700 छात्र मेहनती हैं, फिर भी उनमें से केवल 3 ही चुने जाते हैं। अब मेरा आपसे प्रश्न है: यहाँ भाग्य (Luck) मायने रखता है या नहीं? आप तर्क दे सकते हैं कि वे अधिक आत्मविश्वासी और बुद्धिमान थे। आप जानते हैं, ज्योतिष में आत्मविश्वास मंगल (Mars) से और बुद्धि बुध (Mercury) से आती है। मेरे दृष्टिकोण से, उन 3 छात्रों में बुध, मंगल और 9वाँ भाव (भाग्य स्थान) दूसरों की तुलना में अधिक प्रबल थे।",
      )

      HorizontalDivider(color = Color.White.copy(alpha = 0.35f))

      FateExampleItem(
        accentColor = VividDarkRedStyle.DeepSapphire,
        icon = Icons.Default.Psychology,
        titleEn = "Example 2 · Moon Is Our Mind",
        titleHi = "उदाहरण 2 · चंद्रमा हमारा मन है",
        bodyEn = "Moon is our mind. If the Moon is afflicted very much in the natal chart, the person will definitely be in anxiety and depression. Wearing the proper gemstone on the right finger will rectify bad Moon vibrations.",
        bodyHi = "चंद्रमा हमारा मन है। यदि जन्म कुंडली में चंद्रमा बहुत अधिक पीड़ित (कमजोर/दूषित) हो, तो व्यक्ति निश्चित रूप से चिंता (Anxiety) और अवसाद (Depression) में रहेगा। सही उंगली में उचित रत्न धारण करने से चंद्रमा की नकारात्मक तरंगें (Vibrations) ठीक हो जाती हैं।",
      )

      HorizontalDivider(color = Color.White.copy(alpha = 0.35f))

      FateExampleItem(
        accentColor = VividDarkRedStyle.DeepEmerald,
        icon = Icons.Default.HealthAndSafety,
        titleEn = "Example 3 · Real Case Study (2 Minor Heart Attacks in a Day)",
        titleHi = "उदाहरण 3 · वास्तविक केस स्टडी (एक ही दिन में 2 माइनर हार्ट अटैक)",
        bodyEn = "I am quoting here one of my case studies: a 40-year-old person had 2 minor heart attacks in a single day. Late that same night, his family called me. I immediately opened his Kundli and found Mercury planet was giving the most worst vibrations. I suggested the remedy to rotate anticlockwise 1 bowl of green moong dal 9 times around him. This is not superstition, but a scientific treatment remedy — as green moong dal is related with planet Mercury, and 9 times anticlockwise rotation is to reduce and calm the vibrations of Mercury from him.\n\nResult: his chances of a third heart attack stopped immediately, and now after medical treatment the patient is in normal condition.\n\nOne very interesting point yet to share: on that very night in dinner, he ate green moong dal.",
        bodyHi = "मैं यहाँ अपनी एक वास्तविक केस स्टडी साझा कर रहा हूँ: एक 40 वर्षीय व्यक्ति को एक ही दिन में 2 माइनर हार्ट अटैक आए। उसी रात देर से उनके परिवार का फोन आया। मैंने तुरंत उनकी कुंडली खोली और पाया कि बुध (Mercury) ग्रह सबसे नकारात्मक तरंगें दे रहा था। मैंने उपाय सुझाया कि 1 कटोरी हरी साबुत मूंग दाल लेकर उनके ऊपर से 9 बार उल्टी दिशा (Anticlockwise) में घुमाएँ। यह अंधविश्वास नहीं बल्कि वैज्ञानिक उपचार उपाय है — क्योंकि हरी मूंग दाल बुध ग्रह से जुड़ी होती है और 9 बार उल्टी दिशा में घुमाने से बुध की तीव्र नकारात्मक ऊर्जा शांत और कम होती है।\n\nपरिणाम: तीसरे हार्ट अटैक की संभावना तुरंत रुक गई, और डॉक्टरी उपचार के बाद अब मरीज सामान्य स्थिति में हैं।\n\nएक बहुत ही रोचक बात और: उसी रात के खाने (Dinner) में उन्होंने हरी मूंग दाल ही खाई थी।",
      )

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "Note: Astrological & Vastu remedies always complement — never replace — qualified medical care and treatment. / नोट: ज्योतिष और वास्तु उपाय सदैव चिकित्सकीय उपचार के सहायक हैं, उसका विकल्प नहीं।",
          style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
          color = VividDarkRedStyle.BodyWhiteSoft,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
        )
      }
    }
  }
}

@Composable
private fun FateExampleItem(
  accentColor: Color,
  icon: ImageVector,
  titleEn: String,
  titleHi: String,
  bodyEn: String,
  bodyHi: String,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(7.dp),
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(12.dp),
      color = VividDarkRedStyle.HeadingBg,
      border = BorderStroke(2.dp, accentColor),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Box(
          modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(accentColor),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = titleEn,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
          Text(
            text = titleEn,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = VividDarkRedStyle.HeadingRed,
          )
          Text(
            text = titleHi,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = VividDarkRedStyle.HeadingRed,
          )
        }
      }
    }
    Text(
      text = bodyEn,
      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, lineHeight = 19.sp),
      color = VividDarkRedStyle.BodyWhite,
    )
    Text(
      text = bodyHi,
      style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
      color = VividDarkRedStyle.BodyWhiteSoft,
    )
  }
}

/**
 * Homepage box placed directly after "Don't Take Fate Part of Your Life Casually — Consider Seriously".
 * Uses zero-permission Android Photo Picker (PickVisualMedia VideoOnly) to upload real Vastu work videos.
 */
@Composable
fun ExperiencedSafeHandsCard(
  videos: List<VastuWorkVideo>,
  isParentMode: Boolean,
  onUploadVideo: (Uri, String, String) -> Unit,
  onUploadMultipleVideos: (List<Uri>) -> Unit = { uris -> uris.forEach { onUploadVideo(it, "", "") } },
  onDeleteVideo: (VastuWorkVideo) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var pendingVideoUri by remember { mutableStateOf<Uri?>(null) }
  var pendingTitle by remember { mutableStateOf("") }
  var pendingNote by remember { mutableStateOf("") }
  var playingVideo by remember { mutableStateOf<VastuWorkVideo?>(null) }
  var selectedVideoIds by remember { mutableStateOf<Set<String>>(emptySet()) }
  var isDownloading by remember { mutableStateOf(false) }

  val videoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      pendingVideoUri = uri
      pendingTitle = VastuWorkVideo.resolveDisplayName(context, uri)
      pendingNote = ""
    }
  }

  val multipleVideoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10),
  ) { uris ->
    if (uris.isNotEmpty()) {
      onUploadMultipleVideos(uris)
    }
  }

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("experienced_safe_hands_card"),
    shape = RoundedCornerShape(22.dp),
    color = VividDarkRedStyle.DeepEmerald,
    border = BorderStroke(1.6.dp, Color.White.copy(alpha = 0.85f)),
    shadowElevation = 5.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(11.dp),
    ) {
      RedOnWhiteHeadingBox(
        titleEn = "Don't Worry — You Are in Experienced Safe Hands",
        titleHi = "चिंता न करें — आप अनुभवी और सुरक्षित हाथों में हैं",
        leadingContent = {
          Box(
            modifier = Modifier
              .size(34.dp)
              .clip(CircleShape)
              .background(VividDarkRedStyle.DeepEmerald),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Default.VerifiedUser,
              contentDescription = "Experienced Safe Hands",
              tint = Color.White,
              modifier = Modifier.size(19.dp),
            )
          }
        },
      )

      Text(
        text = "With years of hands-on experience in practical Astro & Vastu treatments, we guide every home, office, and family carefully without fear or superstition. Watch real videos of our Vastu works below.",
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, lineHeight = 19.sp),
        color = VividDarkRedStyle.BodyWhite,
      )
      Text(
        text = "व्यावहारिक ज्योतिष और वास्तु उपचार के वर्षों के अनुभव के साथ, हम बिना किसी डर या अंधविश्वास के प्रत्येक घर, ऑफिस और परिवार का सुरक्षित मार्गदर्शन करते हैं। नीचे हमारे वास्तविक वास्तु कार्यों के वीडियो देखें।",
        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
        color = VividDarkRedStyle.BodyWhiteSoft,
      )

      if (isParentMode) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(
            onClick = {
              videoPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly),
              )
            },
            colors = ButtonDefaults.buttonColors(
              containerColor = Color.White,
              contentColor = VividDarkRedStyle.DeepEmerald,
            ),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 50.dp)
              .testTag("upload_vastu_video_button"),
          ) {
            Icon(
              imageVector = Icons.Default.Videocam,
              contentDescription = "Upload Vastu work video",
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
              text = "Upload Vastu Work Video / वास्तु कार्य वीडियो अपलोड करें",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
              textAlign = TextAlign.Center,
            )
          }

          OutlinedButton(
            onClick = {
              multipleVideoPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly),
              )
            },
            border = BorderStroke(1.2.dp, Color.White),
            shape = RoundedCornerShape(14.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("upload_multiple_vastu_videos_button"),
          ) {
            Icon(
              imageVector = Icons.Default.VideoLibrary,
              contentDescription = "Upload multiple Vastu videos",
              tint = Color.White,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
              text = "Upload Multiple Videos / एक साथ कई वीडियो अपलोड करें",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
              textAlign = TextAlign.Center,
            )
          }
        }
      }

      if (videos.isEmpty()) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = Color.White.copy(alpha = 0.14f),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("vastu_videos_empty_state"),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Default.VideoLibrary,
              contentDescription = "Vastu work videos gallery",
              tint = Color.White,
              modifier = Modifier.size(28.dp),
            )
            Text(
              text = if (isParentMode) {
                "No Vastu work videos uploaded yet. Tap the button above to upload real videos from your device."
              } else {
                "Real Vastu work videos will appear here once uploaded by Dr. Bhuvnesh Gupta."
              },
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
              color = VividDarkRedStyle.BodyWhite,
              textAlign = TextAlign.Center,
            )
            Text(
              text = if (isParentMode) {
                "अभी तक कोई वास्तु कार्य वीडियो अपलोड नहीं किया गया है। अपने डिवाइस से वास्तविक वीडियो जोड़ने के लिए ऊपर दिए बटन पर टैप करें।"
              } else {
                "डॉ. भुवनेश गुप्ता द्वारा वास्तविक वास्तु कार्य वीडियो अपलोड किए जाने के बाद वे यहाँ दिखाई देंगे।"
              },
              style = MaterialTheme.typography.labelSmall,
              color = VividDarkRedStyle.BodyWhiteSoft,
              textAlign = TextAlign.Center,
            )
          }
        }
      } else {
        // Multi-select Download Videos Controls Bar
        val targetVideos = videos.filter { it.id in selectedVideoIds }.ifEmpty { videos }
        val allSelected = videos.isNotEmpty() && selectedVideoIds.size == videos.size
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color.White.copy(alpha = 0.16f),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("vastu_videos_download_bar"),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              TextButton(
                onClick = {
                  selectedVideoIds = if (allSelected) emptySet() else videos.map { it.id }.toSet()
                },
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .testTag("vastu_videos_select_all_button"),
              ) {
                Text(
                  text = if (allSelected) "Clear All" else "Select All (${videos.size})",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                )
              }
              Text(
                text = if (selectedVideoIds.isEmpty()) "Download all videos" else "${selectedVideoIds.size} selected",
                style = MaterialTheme.typography.labelSmall,
                color = VividDarkRedStyle.BodyWhiteSoft,
              )
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                enabled = !isDownloading,
                onClick = {
                  isDownloading = true
                  scope.launch {
                    val count = withContext(Dispatchers.IO) {
                      VastuWorkVideo.saveVideosToDownloads(context.applicationContext, targetVideos)
                    }
                    isDownloading = false
                    Toast.makeText(
                      context,
                      if (count > 0) "Saved $count video(s) to Downloads/Astrolabe_Vastu_Videos" else "Unable to save videos",
                      Toast.LENGTH_LONG,
                    ).show()
                  }
                },
                colors = ButtonDefaults.buttonColors(
                  containerColor = Color.White,
                  contentColor = VividDarkRedStyle.DeepEmerald,
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
                  .testTag("download_multiple_vastu_videos_button"),
              ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text(
                  text = if (isDownloading) "Saving..." else "Download (${targetVideos.size})",
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                  maxLines = 1,
                )
              }
              OutlinedButton(
                onClick = {
                  val ok = VastuWorkVideo.shareMultipleVideos(context, targetVideos)
                  if (!ok) Toast.makeText(context, "Unable to share selected videos.", Toast.LENGTH_SHORT).show()
                },
                border = BorderStroke(1.dp, Color.White),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                  .weight(0.75f)
                  .heightIn(min = 48.dp)
                  .testTag("share_multiple_vastu_videos_button"),
              ) {
                Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(4.dp))
                Text("Share", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
              }
            }
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          videos.forEachIndexed { index, video ->
            val checked = video.id in selectedVideoIds
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = Color.White,
              border = BorderStroke(if (checked) 2.dp else 1.2.dp, if (checked) Color(0xFFFFD54F) else Color.White),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("vastu_video_item_$index"),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Checkbox(
                  checked = checked,
                  onCheckedChange = { isChecked ->
                    selectedVideoIds = if (isChecked) {
                      selectedVideoIds + video.id
                    } else {
                      selectedVideoIds - video.id
                    }
                  },
                  colors = CheckboxDefaults.colors(
                    checkedColor = VividDarkRedStyle.DeepEmerald,
                    uncheckedColor = VividDarkRedStyle.DeepEmerald.copy(alpha = 0.7f),
                  ),
                  modifier = Modifier.testTag("vastu_video_checkbox_$index"),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                  Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = VividDarkRedStyle.DeepEmerald,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  if (video.note.isNotBlank()) {
                    Text(
                      text = video.note,
                      style = MaterialTheme.typography.bodySmall,
                      color = Color(0xFF424242),
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Text(
                    text = video.sizeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF616161),
                  )
                }
                Button(
                  onClick = { playingVideo = video },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = VividDarkRedStyle.DeepEmerald,
                    contentColor = Color.White,
                  ),
                  shape = RoundedCornerShape(10.dp),
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                  modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("play_vastu_video_button_$index"),
                ) {
                  Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Play ${video.title}",
                    modifier = Modifier.size(18.dp),
                  )
                  Spacer(modifier = Modifier.size(2.dp))
                  Text("Play", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
                if (isParentMode) {
                  IconButton(
                    onClick = {
                      selectedVideoIds = selectedVideoIds - video.id
                      onDeleteVideo(video)
                    },
                    modifier = Modifier.testTag("delete_vastu_video_button_$index"),
                  ) {
                    Icon(
                      imageVector = Icons.Default.Delete,
                      contentDescription = "Delete ${video.title}",
                      tint = VividDarkRedStyle.HeadingRed,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  // Upload details dialog after picking a video via zero-permission Photo Picker
  val selectedUri = pendingVideoUri
  if (selectedUri != null) {
    AlertDialog(
      onDismissRequest = { pendingVideoUri = null },
      title = { Text("Save Vastu Work Video") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = pendingTitle,
            onValueChange = { pendingTitle = it },
            label = { Text("Video Title / शीर्षक") },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("vastu_video_title_input"),
          )
          OutlinedTextField(
            value = pendingNote,
            onValueChange = { pendingNote = it },
            label = { Text("Short Note (Optional) / विवरण") },
            maxLines = 3,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("vastu_video_note_input"),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            onUploadVideo(selectedUri, pendingTitle, pendingNote)
            pendingVideoUri = null
          },
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("confirm_save_vastu_video_button"),
        ) {
          Text("Save Video")
        }
      },
      dismissButton = {
        TextButton(
          onClick = { pendingVideoUri = null },
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text("Cancel")
        }
      },
    )
  }

  // In-app VideoView player dialog for uploaded Vastu work videos
  val activeVideo = playingVideo
  if (activeVideo != null) {
    VastuVideoPlayerDialog(
      video = activeVideo,
      onDismiss = { playingVideo = null },
    )
  }
}

@Composable
private fun VastuVideoPlayerDialog(
  video: VastuWorkVideo,
  onDismiss: () -> Unit,
) {
  val fileExists = remember(video.filePath) { File(video.filePath).exists() }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = Color(0xFF141820),
      border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f)),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 24.dp)
        .testTag("vastu_video_player_dialog"),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(VividDarkRedStyle.DeepEmerald)
            .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = video.title,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (video.note.isNotBlank()) {
              Text(
                text = video.note,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.88f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close video player",
              tint = Color.White,
            )
          }
        }

        if (fileExists) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(16f / 9f)
              .background(Color.Black),
            contentAlignment = Alignment.Center,
          ) {
            AndroidView(
              factory = { ctx ->
                VideoView(ctx).apply {
                  val controller = MediaController(ctx)
                  controller.setAnchorView(this)
                  setMediaController(controller)
                  setVideoURI(Uri.fromFile(File(video.filePath)))
                  setOnPreparedListener { mp ->
                    mp.isLooping = false
                    start()
                  }
                }
              },
              modifier = Modifier.fillMaxSize(),
            )
          }
        } else {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "Video file is no longer available on this device.",
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White,
              textAlign = TextAlign.Center,
            )
          }
        }

        TextButton(
          onClick = onDismiss,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("close_vastu_video_player_button"),
        ) {
          Text("Close / बंद करें", color = Color.White, fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}
