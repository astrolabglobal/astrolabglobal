package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.astrology.AstroSettings
import com.example.astrology.BoundReferralLink
import com.example.astrology.DiscountSchemeConfig
import com.example.astrology.DiscountState
import com.example.astrology.GiftBonusTicket
import com.example.astrology.HouseSystem
import com.example.astrology.OrbPreset
import com.example.astrology.SavedPredictiveReport
import com.example.astrology.VastuWorkVideo
import com.example.astrology.ZodiacSystem
import com.example.jaap.JaapSessionRecord
import com.example.vastu.VastuProductCatalogueDefaults
import com.example.vastu.VastuProductItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.astroDataStore by preferencesDataStore(name = "astrolabe_settings")

class SettingsDataStore(private val context: Context) {
  private val keyHouseSystem = stringPreferencesKey("house_system")
  private val keyZodiacSystem = stringPreferencesKey("zodiac_system")
  private val keyOrbPreset = stringPreferencesKey("orb_preset")
  private val keyMinorAspects = booleanPreferencesKey("include_minor_aspects")
  private val keyNodeChiron = booleanPreferencesKey("show_node_and_chiron")
  private val keyActiveChartId = longPreferencesKey("active_chart_id")
  private val keyMerchantUpiId = stringPreferencesKey("merchant_upi_id")
  private val keyPaymentPdfUri = stringPreferencesKey("payment_pdf_uri")
  private val keyPaymentPdfName = stringPreferencesKey("payment_pdf_name")
  private val keyDiscountFirstSaveMs = longPreferencesKey("discount_first_save_ms")
  private val keyDiscountSavedCount = intPreferencesKey("discount_saved_count")
  private val keyDiscountUnlocked = booleanPreferencesKey("discount_unlocked")
  private val keyDiscountFirstPayMs = longPreferencesKey("discount_first_pay_ms")
  private val keyDiscountPayCount = intPreferencesKey("discount_pay_count")
  private val keyBoundRefPromoterId = stringPreferencesKey("bound_ref_promoter_id")
  private val keyBoundRefSenderName = stringPreferencesKey("bound_ref_sender_name")
  private val keyBoundRefAtMs = longPreferencesKey("bound_ref_at_ms")
  private val keyGiftBonusTicketsJson = stringPreferencesKey("gift_bonus_tickets_json")
  private val keyLockedUpiRefs = stringSetPreferencesKey("locked_upi_refs")
  private val keySavedPredictiveReportsJson = stringPreferencesKey("saved_predictive_reports_json")
  private val keyVastuWorkVideosJson = stringPreferencesKey("vastu_work_videos_json")
  private val keyDiscountSchemeJson = stringPreferencesKey("discount_scheme_config_json")
  private val keyStoppedRemedyEntryIds = stringSetPreferencesKey("stopped_remedy_entry_ids")
  private val keyVastuProductsCatalogueJson = stringPreferencesKey("vastu_products_catalogue_json")
  private val keyJaapSessionRecordsJson = stringPreferencesKey("jaap_session_records_json")
  private val keyDailyJaapRemindersEnabled = booleanPreferencesKey("daily_jaap_reminders_enabled")
  private val keyLastMasterCommandId = stringPreferencesKey("last_master_command_id")

  val settingsFlow: Flow<AstroSettings> = context.astroDataStore.data.map { prefs ->
    val house = HouseSystem.entries.firstOrNull { it.name == prefs[keyHouseSystem] } ?: HouseSystem.WHOLE_SIGN
    val zodiac = ZodiacSystem.entries.firstOrNull { it.name == prefs[keyZodiacSystem] } ?: ZodiacSystem.SIDEREAL
    val orb = OrbPreset.entries.firstOrNull { it.name == prefs[keyOrbPreset] } ?: OrbPreset.STANDARD
    AstroSettings(
      houseSystem = house,
      zodiacSystem = zodiac,
      orbPreset = orb,
      includeMinorAspects = prefs[keyMinorAspects] ?: false,
      showNodeAndChiron = prefs[keyNodeChiron] ?: true,
    )
  }

  val activeChartIdFlow: Flow<Long> = context.astroDataStore.data.map { prefs ->
    prefs[keyActiveChartId] ?: -1L
  }

  val merchantUpiIdFlow: Flow<String> = context.astroDataStore.data.map { prefs ->
    prefs[keyMerchantUpiId] ?: ""
  }

  val paymentPdfFlow: Flow<Pair<String, String>> = context.astroDataStore.data.map { prefs ->
    (prefs[keyPaymentPdfUri] ?: "") to (prefs[keyPaymentPdfName] ?: "")
  }

  val discountStateFlow: Flow<DiscountState> = context.astroDataStore.data.map { prefs ->
    DiscountState(
      firstSaveAtMillis = prefs[keyDiscountFirstSaveMs] ?: 0L,
      savedCount = prefs[keyDiscountSavedCount] ?: 0,
      unlocked = prefs[keyDiscountUnlocked] ?: false,
      firstDiscountedPaymentAtMillis = prefs[keyDiscountFirstPayMs] ?: 0L,
      discountedPaymentsCount = prefs[keyDiscountPayCount] ?: 0,
    )
  }

  val boundReferralLinkFlow: Flow<BoundReferralLink?> = context.astroDataStore.data.map { prefs ->
    val pid = prefs[keyBoundRefPromoterId].orEmpty().trim()
    if (pid.isBlank()) {
      null
    } else {
      BoundReferralLink(
        senderPromoterId = pid,
        senderName = prefs[keyBoundRefSenderName].orEmpty().ifBlank { "Astrolabe Promoter ($pid)" },
        boundAtMillis = prefs[keyBoundRefAtMs] ?: 0L,
      )
    }
  }

  val giftBonusTicketsFlow: Flow<List<GiftBonusTicket>> = context.astroDataStore.data.map { prefs ->
    GiftBonusTicket.decodeList(prefs[keyGiftBonusTicketsJson].orEmpty())
  }

  val lockedUpiRefsFlow: Flow<Set<String>> = context.astroDataStore.data.map { prefs ->
    prefs[keyLockedUpiRefs].orEmpty()
  }

  val savedPredictiveReportsFlow: Flow<List<SavedPredictiveReport>> = context.astroDataStore.data.map { prefs ->
    SavedPredictiveReport.decodeList(prefs[keySavedPredictiveReportsJson].orEmpty())
  }

  val vastuWorkVideosFlow: Flow<List<VastuWorkVideo>> = context.astroDataStore.data.map { prefs ->
    VastuWorkVideo.decodeList(prefs[keyVastuWorkVideosJson].orEmpty())
  }

  val discountSchemeConfigFlow: Flow<DiscountSchemeConfig> = context.astroDataStore.data.map { prefs ->
    DiscountSchemeConfig.decode(prefs[keyDiscountSchemeJson].orEmpty())
  }

  val stoppedRemedyEntryIdsFlow: Flow<Set<String>> = context.astroDataStore.data.map { prefs ->
    prefs[keyStoppedRemedyEntryIds].orEmpty()
  }

  val vastuProductsCatalogueFlow: Flow<List<VastuProductItem>> = context.astroDataStore.data.map { prefs ->
    VastuProductCatalogueDefaults.decodeListMergedWithDefaults(prefs[keyVastuProductsCatalogueJson].orEmpty())
  }

  val jaapRecordsFlow: Flow<List<JaapSessionRecord>> = context.astroDataStore.data.map { prefs ->
    JaapSessionRecord.decodeList(prefs[keyJaapSessionRecordsJson].orEmpty())
  }

  val dailyJaapRemindersEnabledFlow: Flow<Boolean> = context.astroDataStore.data.map { prefs ->
    prefs[keyDailyJaapRemindersEnabled] ?: true
  }

  suspend fun updateSettings(settings: AstroSettings) {
    context.astroDataStore.edit { prefs ->
      prefs[keyHouseSystem] = settings.houseSystem.name
      prefs[keyZodiacSystem] = settings.zodiacSystem.name
      prefs[keyOrbPreset] = settings.orbPreset.name
      prefs[keyMinorAspects] = settings.includeMinorAspects
      prefs[keyNodeChiron] = settings.showNodeAndChiron
    }
  }

  suspend fun setActiveChartId(id: Long) {
    context.astroDataStore.edit { prefs ->
      prefs[keyActiveChartId] = id
    }
  }

  suspend fun setMerchantUpiId(upiId: String) {
    context.astroDataStore.edit { prefs ->
      prefs[keyMerchantUpiId] = upiId.trim()
    }
  }

  suspend fun setPaymentPdf(uriString: String, displayName: String) {
    context.astroDataStore.edit { prefs ->
      prefs[keyPaymentPdfUri] = uriString
      prefs[keyPaymentPdfName] = displayName
    }
  }

  suspend fun saveDiscountState(state: DiscountState) {
    context.astroDataStore.edit { prefs ->
      prefs[keyDiscountFirstSaveMs] = state.firstSaveAtMillis
      prefs[keyDiscountSavedCount] = state.savedCount
      prefs[keyDiscountUnlocked] = state.unlocked
      prefs[keyDiscountFirstPayMs] = state.firstDiscountedPaymentAtMillis
      prefs[keyDiscountPayCount] = state.discountedPaymentsCount
    }
  }

  suspend fun saveBoundReferralLink(link: BoundReferralLink) {
    context.astroDataStore.edit { prefs ->
      prefs[keyBoundRefPromoterId] = link.senderPromoterId.trim().uppercase()
      prefs[keyBoundRefSenderName] = link.senderName.trim()
      prefs[keyBoundRefAtMs] = link.boundAtMillis
    }
  }

  suspend fun clearBoundReferralLink() {
    context.astroDataStore.edit { prefs ->
      prefs.remove(keyBoundRefPromoterId)
      prefs.remove(keyBoundRefSenderName)
      prefs.remove(keyBoundRefAtMs)
    }
  }

  suspend fun saveGiftBonusTickets(tickets: List<GiftBonusTicket>) {
    context.astroDataStore.edit { prefs ->
      prefs[keyGiftBonusTicketsJson] = GiftBonusTicket.encodeList(tickets)
    }
  }

  suspend fun addLockedUpiRef(normalizedRef: String) {
    if (normalizedRef.length < 4) return
    context.astroDataStore.edit { prefs ->
      val current = prefs[keyLockedUpiRefs].orEmpty()
      prefs[keyLockedUpiRefs] = current + normalizedRef
    }
  }

  suspend fun saveLockedUpiRefs(refs: Set<String>) {
    context.astroDataStore.edit { prefs ->
      prefs[keyLockedUpiRefs] = refs
    }
  }

  suspend fun savePredictiveReports(reports: List<SavedPredictiveReport>) {
    context.astroDataStore.edit { prefs ->
      prefs[keySavedPredictiveReportsJson] = SavedPredictiveReport.encodeList(reports)
    }
  }

  suspend fun saveVastuWorkVideos(videos: List<VastuWorkVideo>) {
    context.astroDataStore.edit { prefs ->
      prefs[keyVastuWorkVideosJson] = VastuWorkVideo.encodeList(videos)
    }
  }

  suspend fun saveDiscountSchemeConfig(config: DiscountSchemeConfig) {
    context.astroDataStore.edit { prefs ->
      prefs[keyDiscountSchemeJson] = config.encode()
    }
  }

  suspend fun markRemedyStopped(entryId: Long) {
    if (entryId <= 0L) return
    context.astroDataStore.edit { prefs ->
      prefs[keyStoppedRemedyEntryIds] = prefs[keyStoppedRemedyEntryIds].orEmpty() + entryId.toString()
    }
  }

  suspend fun saveStoppedRemedyEntryIds(ids: Set<String>) {
    context.astroDataStore.edit { prefs ->
      prefs[keyStoppedRemedyEntryIds] = ids
    }
  }

  suspend fun saveVastuProductsCatalogue(items: List<VastuProductItem>) {
    context.astroDataStore.edit { prefs ->
      prefs[keyVastuProductsCatalogueJson] = VastuProductCatalogueDefaults.encodeList(items)
    }
  }

  suspend fun saveJaapRecords(records: List<JaapSessionRecord>) {
    context.astroDataStore.edit { prefs ->
      prefs[keyJaapSessionRecordsJson] = JaapSessionRecord.encodeList(records)
    }
  }

  val lastMasterCommandIdFlow: Flow<String> = context.astroDataStore.data.map { prefs ->
    prefs[keyLastMasterCommandId].orEmpty()
  }

  suspend fun setDailyJaapRemindersEnabled(enabled: Boolean) {
    context.astroDataStore.edit { prefs ->
      prefs[keyDailyJaapRemindersEnabled] = enabled
    }
  }

  suspend fun setLastMasterCommandId(commandId: String) {
    context.astroDataStore.edit { prefs ->
      prefs[keyLastMasterCommandId] = commandId
    }
  }
}
