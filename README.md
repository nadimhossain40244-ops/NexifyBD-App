# Digital Khata Pro

Modern Fintech Blue & White Android shop ledger starter project.

## Current starter features
- Room database for customers and ledger entries
- Dashboard with outstanding balance, expenses and transaction count
- Customer creation and search
- Add due, receive payment and record expenses
- Transaction history
- Basic PDF business report
- Bengali/English interface toggle
- Biometric authentication prompt test
- GitHub Actions workflow to build a debug APK

## Build APK using GitHub Actions (phone-friendly)
1. Create a GitHub repository named `digital-khata-pro`.
2. Upload the contents of this ZIP to the repository root (not the ZIP file itself).
3. Open the repository's **Actions** tab.
4. Select **Build Android APK** and tap **Run workflow**, or push to `main`.
5. When the workflow finishes, open the run and download the `Digital-Khata-Pro-debug` artifact.
6. Extract the artifact ZIP; install `app-debug.apk` on your Android phone.

## Important implementation notes
This is a starter build, not yet a production-ready accounting product. Backup/restore buttons are placeholders. PIN setup, automated cloud backup, date-filtered daily/monthly reports, customer-specific WhatsApp reminders, and PDF invoice/receipt workflows still need implementation and testing. The PDF report currently uses a basic English layout. Test all balances with sample data before using it for real shop accounts.

## Package
`com.digitalkhata.pro`
