package com.miqat.app.news

data class Authority(val code: String, val country: String, val authority: String)

/**
 * Who announces the start of Ramadan and the Eids in each country. This is a reference list of the bodies
 * only: no date is ever shown for a country until an announcement carrying an official source link is added.
 * Please check names before relying on them; some countries have more than one body.
 */
object OfficialAuthorities {
    val all: List<Authority> = listOf(
        Authority("DZ", "Algeria", "Ministry of Religious Affairs and Endowments"),
        Authority("BH", "Bahrain", "Supreme Council for Islamic Affairs"),
        Authority("BD", "Bangladesh", "National Moon Sighting Committee (Islamic Foundation)"),
        Authority("BN", "Brunei", "Ministry of Religious Affairs"),
        Authority("EG", "Egypt", "Dar al-Ifta al-Misriyyah"),
        Authority("FR", "France", "Grande Mosquée de Paris / French Council of the Muslim Faith (CFCM)"),
        Authority("IN", "India", "Markazi Chand Committee and regional committees"),
        Authority("ID", "Indonesia", "Ministry of Religious Affairs (Sidang Isbat)"),
        Authority("IR", "Iran", "Office of the Supreme Leader"),
        Authority("IQ", "Iraq", "Sunni Endowment Office and the Office of Grand Ayatollah al-Sistani"),
        Authority("JO", "Jordan", "Ministry of Awqaf, Islamic Affairs and Holy Places / Dar al-Ifta"),
        Authority("KW", "Kuwait", "Ministry of Awqaf and Islamic Affairs"),
        Authority("LB", "Lebanon", "Dar al-Fatwa"),
        Authority("LY", "Libya", "Dar al-Ifta"),
        Authority("MY", "Malaysia", "Keeper of the Rulers' Seal (Penyimpan Mohor Besar Raja-Raja)"),
        Authority("MR", "Mauritania", "Ministry of Islamic Affairs"),
        Authority("MA", "Morocco", "Ministry of Habous and Islamic Affairs"),
        Authority("NG", "Nigeria", "Sultan of Sokoto / Nigerian Supreme Council for Islamic Affairs"),
        Authority("OM", "Oman", "Ministry of Endowments and Religious Affairs"),
        Authority("PK", "Pakistan", "Central Ruet-e-Hilal Committee"),
        Authority("PS", "Palestine", "Dar al-Ifta (Palestine)"),
        Authority("QA", "Qatar", "Ministry of Awqaf and Islamic Affairs"),
        Authority("SA", "Saudi Arabia", "Supreme Court"),
        Authority("SG", "Singapore", "Islamic Religious Council of Singapore (MUIS)"),
        Authority("ZA", "South Africa", "Moon-sighting committees, including the Muslim Judicial Council"),
        Authority("SY", "Syria", "Ministry of Awqaf"),
        Authority("TN", "Tunisia", "Office of the Mufti of the Republic"),
        Authority("TR", "Turkey", "Presidency of Religious Affairs (Diyanet)"),
        Authority("AE", "United Arab Emirates", "Fatwa Council and Moon-Sighting Committee"),
        Authority("GB", "United Kingdom", "No single authority: several committees and mosques"),
        Authority("US", "United States", "Fiqh Council of North America and local committees")
    )
}
