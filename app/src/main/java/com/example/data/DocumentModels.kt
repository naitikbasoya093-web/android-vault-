package com.example.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.HowToVote
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.*

enum class DocumentCategory(
    val title: String,
    val shortTitle: String,
    val icon: ImageVector,
    val accent: Color
) {
    IDENTITY("Identity Proofs", "Identity", Icons.Rounded.Fingerprint, PrismCyan),
    BANK_CARDS("Bank & Cards", "Banking", Icons.Rounded.AccountBalance, SaffronGold),
    VEHICLES("Vehicles & RTO", "Vehicles", Icons.Rounded.DirectionsCar, EmeraldShield),
    HEALTH_EDU("Health & Education", "Health & Edu", Icons.Rounded.HealthAndSafety, Color(0xFF4FD1C5)),
    PROPERTY_TAX("Property & Tax", "Property & Tax", Icons.Rounded.HomeWork, PrismIndigo),
    OTHER("Other Files", "Other", Icons.Rounded.Description, Color(0xFF94A3B8))
}

enum class IndianDocType(
    val displayName: String,
    val subtitleLabel: String,
    val category: DocumentCategory,
    val primaryNumberLabel: String,
    val primaryNumberHint: String,
    val secondaryLabel: String,
    val secondaryHint: String,
    val extraLabel: String,
    val extraHint: String,
    val icon: ImageVector,
    val gradientStart: Color,
    val gradientEnd: Color,
    val accentColor: Color,
    val isWalletCard: Boolean = false,
    val showTricolorLine: Boolean = false
) {
    AADHAAR(
        displayName = "Aadhaar Card",
        subtitleLabel = "UIDAI IDENTITY",
        category = DocumentCategory.IDENTITY,
        primaryNumberLabel = "Aadhaar Number",
        primaryNumberHint = "1234 5678 9012",
        secondaryLabel = "VID / Address",
        secondaryHint = "City, State - PIN",
        extraLabel = "DOB / Gender",
        extraHint = "15 Aug 1996 • Male",
        icon = Icons.Rounded.Fingerprint,
        gradientStart = CardAadhaarStart,
        gradientEnd = CardAadhaarEnd,
        accentColor = PrismCyan,
        isWalletCard = true,
        showTricolorLine = true
    ),
    PAN(
        displayName = "PAN Card",
        subtitleLabel = "INCOME TAX DEPT",
        category = DocumentCategory.IDENTITY,
        primaryNumberLabel = "PAN Number",
        primaryNumberHint = "ABCDE1234F",
        secondaryLabel = "Father's Name",
        secondaryHint = "Guardian / Father's Name",
        extraLabel = "Date of Birth",
        extraHint = "15 Aug 1996",
        icon = Icons.Rounded.Badge,
        gradientStart = CardPanStart,
        gradientEnd = CardPanEnd,
        accentColor = Color(0xFF60A5FA),
        isWalletCard = true,
        showTricolorLine = true
    ),
    PASSPORT(
        displayName = "Indian Passport",
        subtitleLabel = "REPUBLIC OF INDIA",
        category = DocumentCategory.IDENTITY,
        primaryNumberLabel = "Passport Number",
        primaryNumberHint = "Z1234567",
        secondaryLabel = "Place of Issue",
        secondaryHint = "Regional Passport Office",
        extraLabel = "Nationality / Type",
        extraHint = "IND • Type P",
        icon = Icons.Rounded.MenuBook,
        gradientStart = CardPassportStart,
        gradientEnd = CardPassportEnd,
        accentColor = SaffronGold,
        isWalletCard = true,
        showTricolorLine = true
    ),
    VOTER_ID(
        displayName = "Voter ID (EPIC)",
        subtitleLabel = "ELECTION COMMISSION",
        category = DocumentCategory.IDENTITY,
        primaryNumberLabel = "EPIC Number",
        primaryNumberHint = "ABC1234567",
        secondaryLabel = "Constituency",
        secondaryHint = "Assembly Constituency",
        extraLabel = "Part / Serial No",
        extraHint = "Part 42 • Sl. 118",
        icon = Icons.Rounded.HowToVote,
        gradientStart = CardVoterStart,
        gradientEnd = CardVoterEnd,
        accentColor = Color(0xFF818CF8),
        isWalletCard = true,
        showTricolorLine = true
    ),
    DRIVING_LICENSE(
        displayName = "Driving Licence",
        subtitleLabel = "TRANSPORT AUTHORITY",
        category = DocumentCategory.IDENTITY,
        primaryNumberLabel = "DL Number",
        primaryNumberHint = "DL-0420220012345",
        secondaryLabel = "Vehicle Class / RTO",
        secondaryHint = "MCWG, LMV • DL-04",
        extraLabel = "Blood Group",
        extraHint = "O+",
        icon = Icons.Rounded.DirectionsCar,
        gradientStart = CardLicenseStart,
        gradientEnd = CardLicenseEnd,
        accentColor = SaffronGold,
        isWalletCard = true,
        showTricolorLine = true
    ),
    RATION_CARD(
        displayName = "Ration Card",
        subtitleLabel = "FOOD & CIVIL SUPPLIES",
        category = DocumentCategory.IDENTITY,
        primaryNumberLabel = "Card Number",
        primaryNumberHint = "071234567890",
        secondaryLabel = "Card Type / State",
        secondaryHint = "PHH / AAY • State",
        extraLabel = "Family Members",
        extraHint = "4 Members",
        icon = Icons.Rounded.VerifiedUser,
        gradientStart = CardAadhaarStart,
        gradientEnd = CardOtherEnd,
        accentColor = Color(0xFFFBBF24)
    ),
    DEBIT_CARD(
        displayName = "Debit Card",
        subtitleLabel = "BANK DEBIT CARD",
        category = DocumentCategory.BANK_CARDS,
        primaryNumberLabel = "Card Number",
        primaryNumberHint = "4532 8810 2390 4829",
        secondaryLabel = "Bank & Network",
        secondaryHint = "HDFC Bank • RuPay / Visa",
        extraLabel = "CVV / PIN Hint",
        extraHint = "CVV: 412 • ATM Active",
        icon = Icons.Rounded.CreditCard,
        gradientStart = CardDebitStart,
        gradientEnd = CardDebitEnd,
        accentColor = PrismCyan,
        isWalletCard = true
    ),
    CREDIT_CARD(
        displayName = "Credit Card",
        subtitleLabel = "PLATINUM CREDIT",
        category = DocumentCategory.BANK_CARDS,
        primaryNumberLabel = "Card Number",
        primaryNumberHint = "5412 7534 9120 7741",
        secondaryLabel = "Issuer & Limit",
        secondaryHint = "ICICI Bank • ₹2,50,000",
        extraLabel = "CVV / Billing Day",
        extraHint = "CVV: 839 • Bill 12th",
        icon = Icons.Rounded.Payments,
        gradientStart = CardCreditStart,
        gradientEnd = CardCreditEnd,
        accentColor = PrismIndigo,
        isWalletCard = true
    ),
    BANK_PASSBOOK(
        displayName = "Bank Passbook",
        subtitleLabel = "SAVINGS ACCOUNT",
        category = DocumentCategory.BANK_CARDS,
        primaryNumberLabel = "Account Number",
        primaryNumberHint = "382910445612",
        secondaryLabel = "IFSC & Branch",
        secondaryHint = "SBIN0001234 • Connaught Place",
        extraLabel = "Customer ID / MICR",
        extraHint = "CIF: 8821903 • MICR: 110002",
        icon = Icons.Rounded.Book,
        gradientStart = CardPassbookStart,
        gradientEnd = CardPassbookEnd,
        accentColor = EmeraldShield,
        isWalletCard = true
    ),
    CHEQUE_LEAF(
        displayName = "Cancelled Cheque",
        subtitleLabel = "BANK VERIFICATION",
        category = DocumentCategory.BANK_CARDS,
        primaryNumberLabel = "Account / Cheque No",
        primaryNumberHint = "A/C • Cheque 004512",
        secondaryLabel = "IFSC & Bank",
        secondaryHint = "AXIS0000421 • Axis Bank",
        extraLabel = "Branch Address",
        extraHint = "Main Branch",
        icon = Icons.Rounded.AccountBalance,
        gradientStart = CardPassbookStart,
        gradientEnd = CardAadhaarEnd,
        accentColor = Color(0xFF34D399)
    ),
    RC_BOOK(
        displayName = "RC Book (Vehicle)",
        subtitleLabel = "REGISTRATION CERT",
        category = DocumentCategory.VEHICLES,
        primaryNumberLabel = "Registration Number",
        primaryNumberHint = "MH 12 AB 1234",
        secondaryLabel = "Chassis / Engine No",
        secondaryHint = "MAT628... • K12M...",
        extraLabel = "Fuel / Model",
        extraHint = "Petrol • Compact SUV",
        icon = Icons.Rounded.DirectionsCar,
        gradientStart = CardVehicleStart,
        gradientEnd = CardVehicleEnd,
        accentColor = EmeraldShield,
        isWalletCard = true
    ),
    MOTOR_INSURANCE(
        displayName = "Motor Insurance",
        subtitleLabel = "VEHICLE POLICY",
        category = DocumentCategory.VEHICLES,
        primaryNumberLabel = "Policy Number",
        primaryNumberHint = "POL/2026/88412",
        secondaryLabel = "Insurer & Vehicle",
        secondaryHint = "New India • MH 12 AB 1234",
        extraLabel = "IDV / Helpline",
        extraHint = "IDV ₹6.8L • 1800-XXX-XXXX",
        icon = Icons.Rounded.Shield,
        gradientStart = CardVehicleStart,
        gradientEnd = CardPanEnd,
        accentColor = PrismCyan
    ),
    PUC_CERTIFICATE(
        displayName = "PUC Certificate",
        subtitleLabel = "POLLUTION UNDER CONTROL",
        category = DocumentCategory.VEHICLES,
        primaryNumberLabel = "Certificate Number",
        primaryNumberHint = "PUC-2026-09124",
        secondaryLabel = "Vehicle Registration",
        secondaryHint = "MH 12 AB 1234",
        extraLabel = "Emission Norms",
        extraHint = "BS-VI • Passed",
        icon = Icons.Rounded.VerifiedUser,
        gradientStart = CardPassbookStart,
        gradientEnd = CardVehicleEnd,
        accentColor = Color(0xFF4ADE80)
    ),
    ABHA_HEALTH(
        displayName = "ABHA Health ID",
        subtitleLabel = "AYUSHMAN BHARAT",
        category = DocumentCategory.HEALTH_EDU,
        primaryNumberLabel = "ABHA Number",
        primaryNumberHint = "91-4521-8830-1924",
        secondaryLabel = "ABHA Address",
        secondaryHint = "name@abdm",
        extraLabel = "Blood Group / Allergy",
        extraHint = "O+ • No known allergies",
        icon = Icons.Rounded.LocalHospital,
        gradientStart = CardHealthStart,
        gradientEnd = CardHealthEnd,
        accentColor = Color(0xFF4FD1C5),
        isWalletCard = true
    ),
    HEALTH_INSURANCE(
        displayName = "Health Insurance",
        subtitleLabel = "MEDICAL COVER",
        category = DocumentCategory.HEALTH_EDU,
        primaryNumberLabel = "Policy / Member ID",
        primaryNumberHint = "HLT-99482104",
        secondaryLabel = "Insurer & Sum Insured",
        secondaryHint = "Star Health • ₹10,00,000",
        extraLabel = "TPA Helpline",
        extraHint = "Cashless Card Active",
        icon = Icons.Rounded.HealthAndSafety,
        gradientStart = CardHealthStart,
        gradientEnd = CardCreditEnd,
        accentColor = EmeraldShield
    ),
    DEGREE_MARKSHEET(
        displayName = "Degree / Marksheet",
        subtitleLabel = "ACADEMIC RECORD",
        category = DocumentCategory.HEALTH_EDU,
        primaryNumberLabel = "Roll / Cert Number",
        primaryNumberHint = "UNI-2024-CS-041",
        secondaryLabel = "University / Board",
        secondaryHint = "CBSE / University Name",
        extraLabel = "CGPA / Year",
        extraHint = "8.9 CGPA • 2024",
        icon = Icons.Rounded.School,
        gradientStart = CardTaxStart,
        gradientEnd = CardOtherEnd,
        accentColor = PrismIndigo
    ),
    PROPERTY_DEED(
        displayName = "Property Deed",
        subtitleLabel = "LAND & REGISTRATION",
        category = DocumentCategory.PROPERTY_TAX,
        primaryNumberLabel = "Reg / Khasra No",
        primaryNumberHint = "SUB-REG/2023/4421",
        secondaryLabel = "Location / Survey",
        secondaryHint = "Plot No, Locality, City",
        extraLabel = "Area / SRO",
        extraHint = "1200 Sq.ft • SRO East",
        icon = Icons.Rounded.HomeWork,
        gradientStart = CardTaxStart,
        gradientEnd = CardTaxEnd,
        accentColor = SaffronGold
    ),
    ITR_TAX(
        displayName = "ITR Acknowledgement",
        subtitleLabel = "INCOME TAX RETURN",
        category = DocumentCategory.PROPERTY_TAX,
        primaryNumberLabel = "Acknowledgement No",
        primaryNumberHint = "451982340112945",
        secondaryLabel = "Assessment Year / Form",
        secondaryHint = "AY 2026-27 • ITR-1",
        extraLabel = "Filing Status",
        extraHint = "Verified • E-Filed",
        icon = Icons.Rounded.ReceiptLong,
        gradientStart = CardPanStart,
        gradientEnd = CardTaxEnd,
        accentColor = Color(0xFF818CF8)
    ),
    GST_CERTIFICATE(
        displayName = "GST Certificate",
        subtitleLabel = "BUSINESS TAX ID",
        category = DocumentCategory.PROPERTY_TAX,
        primaryNumberLabel = "GSTIN",
        primaryNumberHint = "07ABCDE1234F1Z5",
        secondaryLabel = "Trade / Legal Name",
        secondaryHint = "Enterprise Name",
        extraLabel = "Constitution / State",
        extraHint = "Proprietorship • Delhi",
        icon = Icons.Rounded.ReceiptLong,
        gradientStart = CardTaxStart,
        gradientEnd = CardDebitEnd,
        accentColor = PrismCyan
    ),
    UTILITY_BILL(
        displayName = "Utility Bill",
        subtitleLabel = "ADDRESS PROOF",
        category = DocumentCategory.PROPERTY_TAX,
        primaryNumberLabel = "CA / Consumer Number",
        primaryNumberHint = "CA-102948572",
        secondaryLabel = "Provider",
        secondaryHint = "BSES / Tata Power / Gas",
        extraLabel = "Billing Cycle",
        extraHint = "Monthly • Auto-Pay",
        icon = Icons.Rounded.ElectricBolt,
        gradientStart = CardOtherStart,
        gradientEnd = CardOtherEnd,
        accentColor = SaffronGold
    ),
    OTHER_DOC(
        displayName = "Custom Document",
        subtitleLabel = "ENCRYPTED FILE",
        category = DocumentCategory.OTHER,
        primaryNumberLabel = "Reference Number",
        primaryNumberHint = "Optional ID or Ref #",
        secondaryLabel = "Issuer / Organization",
        secondaryHint = "Issuer name",
        extraLabel = "Tag / Folder Note",
        extraHint = "Optional extra detail",
        icon = Icons.Rounded.Description,
        gradientStart = CardOtherStart,
        gradientEnd = CardOtherEnd,
        accentColor = PrismCyan
    );

    companion object {
        fun fromName(name: String): IndianDocType =
            entries.firstOrNull { it.name == name } ?: OTHER_DOC
    }
}

/**
 * Decrypted domain model held only in memory while the vault is unlocked.
 */
data class VaultDocument(
    val id: Long = 0L,
    val cloudId: String = "",
    val type: IndianDocType,
    val title: String,
    val holderName: String,
    val primaryNumber: String,
    val secondaryInfo: String,
    val extraInfo: String,
    val issueDate: String,
    val expiryDate: String,
    val notes: String,
    val isFavorite: Boolean,
    val isExample: Boolean,
    val frontFileName: String? = null,
    val frontMimeType: String? = null,
    val frontFileSizeBytes: Long = 0L,
    val backFileName: String? = null,
    val backMimeType: String? = null,
    val backFileSizeBytes: Long = 0L,
    val updatedAtEpochMs: Long = System.currentTimeMillis()
) {
    val hasAttachments: Boolean get() = !frontFileName.isNullOrBlank() || !backFileName.isNullOrBlank()
    val totalAttachmentBytes: Long get() = frontFileSizeBytes + backFileSizeBytes

    fun maskedPrimaryNumber(): String {
        val raw = primaryNumber.trim()
        if (raw.isEmpty()) return "Not added"
        if (raw.length <= 4) return "•".repeat(raw.length)
        val clean = raw.replace(" ", "").replace("-", "")
        val lastFour = clean.takeLast(4)
        return when (type) {
            IndianDocType.AADHAAR -> "•••• •••• $lastFour"
            IndianDocType.DEBIT_CARD, IndianDocType.CREDIT_CARD -> "•••• •••• •••• $lastFour"
            IndianDocType.PAN -> "•••••$lastFour"
            IndianDocType.BANK_PASSBOOK -> "••••••••$lastFour"
            else -> {
                val visibleCount = minOf(4, raw.length)
                val maskCount = (raw.length - visibleCount).coerceAtLeast(4).coerceAtMost(10)
                "•".repeat(maskCount) + raw.takeLast(visibleCount)
            }
        }
    }
}

fun formatBytesCompact(bytes: Long): String {
    if (bytes <= 0L) return "0 KB"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return "%.0f KB".format(kb.coerceAtLeast(1.0))
    val mb = kb / 1024.0
    return "%.1f MB".format(mb)
}
