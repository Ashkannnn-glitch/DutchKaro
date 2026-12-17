# Ledger architecture

## What runs today

The activity collects a payer, names, amounts and line assignments. It builds a validated Kotlin Bill before enabling a save. Ledger.kt has no Android dependencies. Each price is an integer number of paise. Shares for every item must sum to the receipt total across the bill. An indivisible remainder is distributed in participant order among the people sharing that line.

For personal spending, add only the first participant’s shares. When that participant pays, each other positive share is a receivable. When someone else pays, only the first participant’s share is a payable to that payer. Debts between third parties do not appear in the device owner’s balances. The dashboard and friend detail use the same calculations.

Vault.kt encrypts a versioned JSON snapshot with AES-256-GCM using Android Keystore, a fresh IV per write and an authenticated version label. An AtomicFile in the no-backup directory holds the IV and ciphertext. The UI does not replace its working list until the save returns. Read errors stop the app from silently starting an empty ledger. No key, bill data or debug APK belongs in Git.

The app currently uses one local profile. No authentication is required to view data on an unlocked phone. The build is debuggable and has not had an independent audit. Only use fictional data. Uninstalling or losing the key can make data unrecoverable.

## Proposed relational model for the next iteration

These tables describe the intended database migration. The preview does not create a database.

| Relation | Identity and fields | Rules |
| --- | --- | --- |
| Person | Random local ID, display name, optional linked account ID | Never match accounts by name |
| Bill | ID, owner, currency, active revision | Owner authorizes edits |
| Revision | Bill ID and version, merchant, payer ID, total paise, time | Append a new revision on edits |
| Item | Revision and line ID, label, allocation method, unit price | Positive amounts, INR only initially |
| Allocation | Item and person IDs, quantity, allocated paise | Sum within a revision must match the receipt |
| Share | Revision and debtor IDs, creditor ID, amount, acceptance | Disputed shares pause collection |
| Payment | Unique order ID, share ID, amount, provider event and payment IDs | Verify parties, revision, currency and amount server-side |
| Ledger entry | Unique event ID, share ID, signed amount, timestamp | Append a compensating event for a reversal |
| Outbox | Event ID and recipient ID, delivery state | Retry only for authorized participants |

Migrate under a transaction after a successful authenticated read. Check reconstructed per-bill shares and per-person balances before switching readers. Preserve the old ciphertext until the migration succeeds. Keep guest data local unless the user opts into account linking.

## Settlement boundary

A payment notification can suggest a transaction for review. It cannot settle a share. Live settlement depends on an authorized provider that supports the required peer transfer. Validate its response on the server. Lock the share and deduplicate the event and payment IDs before applying the payment and saving the outbox records in the same transaction. A partial payment changes only the referenced share. A full payment removes it from outstanding balances and preserves the receipt. Reconcile pending, failed and reversed payments separately. Do not send raw receipts in push notifications.

Before public testing, add device-level storage and recovery tests, authentication, migration tests, access-control tests and a separate release signing process.
