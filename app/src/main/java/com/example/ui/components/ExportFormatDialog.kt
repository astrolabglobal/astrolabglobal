package com.example.ui.components

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.astrology.DocumentExportHelper
import com.example.astrology.ExportDocFormat
import com.example.astrology.ExportPayload
import com.example.ui.theme.CelestialOutline
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IndigoElevated
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.PaymentGreen
import com.example.ui.theme.StarlightIvory
import com.example.ui.theme.StarlightMuted
import com.example.ui.theme.TrineTeal

/**
 * Format picker dialog letting Master DB admins and clients export a record or
 * commission report to Excel (.xls), Word (.doc), or PDF (.pdf) — either saving
 * directly via SAF or sharing to a laptop via FileProvider.
 */
@Composable
fun ExportFormatDialog(
  dialogTitle: String,
  payload: ExportPayload,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  var pendingSaveFormat by remember { mutableStateOf<ExportDocFormat?>(null) }

  val excelSaveLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument(ExportDocFormat.EXCEL.mimeType),
  ) { uri ->
    if (uri != null) {
      val res = DocumentExportHelper.writeToUri(
        context = context,
        uri = uri,
        bytes = DocumentExportHelper.generateBytes(payload, ExportDocFormat.EXCEL),
      )
      Toast.makeText(
        context,
        if (res.isSuccess) "Excel report saved!" else "Save failed: ${res.exceptionOrNull()?.message}",
        Toast.LENGTH_SHORT,
      ).show()
      if (res.isSuccess) onDismiss()
    }
    pendingSaveFormat = null
  }

  val wordSaveLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument(ExportDocFormat.WORD.mimeType),
  ) { uri ->
    if (uri != null) {
      val res = DocumentExportHelper.writeToUri(
        context = context,
        uri = uri,
        bytes = DocumentExportHelper.generateBytes(payload, ExportDocFormat.WORD),
      )
      Toast.makeText(
        context,
        if (res.isSuccess) "Word document saved!" else "Save failed: ${res.exceptionOrNull()?.message}",
        Toast.LENGTH_SHORT,
      ).show()
      if (res.isSuccess) onDismiss()
    }
    pendingSaveFormat = null
  }

  val pdfSaveLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument(ExportDocFormat.PDF.mimeType),
  ) { uri ->
    if (uri != null) {
      val res = DocumentExportHelper.writeToUri(
        context = context,
        uri = uri,
        bytes = DocumentExportHelper.generateBytes(payload, ExportDocFormat.PDF),
      )
      Toast.makeText(
        context,
        if (res.isSuccess) "PDF document saved!" else "Save failed: ${res.exceptionOrNull()?.message}",
        Toast.LENGTH_SHORT,
      ).show()
      if (res.isSuccess) onDismiss()
    }
    pendingSaveFormat = null
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MidnightSurface,
      border = BorderStroke(1.5.dp, ChampagneGold.copy(alpha = 0.7f)),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("export_format_dialog"),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = dialogTitle,
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = StarlightIvory,
            )
            Text(
              text = "Excel, Word या PDF चुनें (Save या Laptop पर Share करें)",
              style = MaterialTheme.typography.labelSmall,
              color = StarlightMuted,
            )
          }
          IconButton(onClick = onDismiss) {
            Icon(Icons.Default.Close, contentDescription = "Close export dialog", tint = StarlightMuted)
          }
        }

        ExportOptionCard(
          icon = Icons.Default.TableChart,
          accent = PaymentGreen,
          title = "Excel Spreadsheet (.xls)",
          subtitle = "Opens in Microsoft Excel / Google Sheets",
          saveTestTag = "export_save_excel_button",
          shareTestTag = "export_share_excel_button",
          onSave = {
            pendingSaveFormat = ExportDocFormat.EXCEL
            excelSaveLauncher.launch("${payload.baseFileName}.xls")
          },
          onShare = {
            val res = DocumentExportHelper.createShareIntent(context, payload, ExportDocFormat.EXCEL)
            res.onSuccess { context.startActivity(it) }
              .onFailure { Toast.makeText(context, "Share failed: ${it.message}", Toast.LENGTH_SHORT).show() }
          },
        )

        ExportOptionCard(
          icon = Icons.Default.Description,
          accent = TrineTeal,
          title = "Word Document (.doc)",
          subtitle = "Opens in Microsoft Word / LibreOffice Writer",
          saveTestTag = "export_save_word_button",
          shareTestTag = "export_share_word_button",
          onSave = {
            pendingSaveFormat = ExportDocFormat.WORD
            wordSaveLauncher.launch("${payload.baseFileName}.doc")
          },
          onShare = {
            val res = DocumentExportHelper.createShareIntent(context, payload, ExportDocFormat.WORD)
            res.onSuccess { context.startActivity(it) }
              .onFailure { Toast.makeText(context, "Share failed: ${it.message}", Toast.LENGTH_SHORT).show() }
          },
        )

        ExportOptionCard(
          icon = Icons.Default.PictureAsPdf,
          accent = ChampagneGold,
          title = "PDF Report (.pdf)",
          subtitle = "Ready to print or transfer to laptop",
          saveTestTag = "export_save_pdf_button",
          shareTestTag = "export_share_pdf_button",
          onSave = {
            pendingSaveFormat = ExportDocFormat.PDF
            pdfSaveLauncher.launch("${payload.baseFileName}.pdf")
          },
          onShare = {
            val res = DocumentExportHelper.createShareIntent(context, payload, ExportDocFormat.PDF)
            res.onSuccess { context.startActivity(it) }
              .onFailure { Toast.makeText(context, "Share failed: ${it.message}", Toast.LENGTH_SHORT).show() }
          },
        )
      }
    }
  }
}

@Composable
private fun ExportOptionCard(
  icon: ImageVector,
  accent: Color,
  title: String,
  subtitle: String,
  saveTestTag: String,
  shareTestTag: String,
  onSave: () -> Unit,
  onShare: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = IndigoElevated,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = StarlightIvory,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = StarlightMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Button(
          onClick = onSave,
          colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag(saveTestTag),
        ) {
          Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.size(4.dp))
          Text("Save File", style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
        OutlinedButton(
          onClick = onShare,
          border = BorderStroke(1.dp, CelestialOutline),
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag(shareTestTag),
        ) {
          Icon(Icons.Default.Share, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.size(4.dp))
          Text("Send to Laptop", style = MaterialTheme.typography.labelMedium, color = accent, maxLines = 1)
        }
      }
    }
  }
}
