# DutchKaro

DutchKaro is an expense tracker and bill-splitting project for people who share meals, groceries and everyday costs. The goal is to answer two questions together — **how much do I owe, and what was it for?**

**Project status** — Try the [offline Android preview](apps/android/README.md) or run the JavaScript calculation demo below. The Android client supports personal expenses, equal splits, quantities, selected participants, fixed amounts and per-friend history. Use sample data only. Live payments and the hosted website are still planned.

## Run the demo

Use Node.js 24 or newer. No package installation, bank account or API key is required.

```sh
git clone https://github.com/Ashkannnn-glitch/DutchKaro.git
cd DutchKaro
node apps/web/demo.mjs
node --test apps/web/split.test.mjs
```

The demo uses a fictional ₹1,600 dinner for four. If you paid the bill, your personal expense is **₹400**. The other three shares add up to **₹1,200** to collect. The demo also checks whether this crosses a ₹200 collection limit.

The [calculation code](apps/web/split.mjs) uses integer paise. The first participant pays, and any leftover paise go to participants in list order. An alert triggers when a balance moves from below its limit to the limit or above it. Check money owed and money to collect separately.

## How a shared balance works

Imagine Rahul also took two packs of chips and two colas on a grocery run. His share includes those items and a quarter of the household staples.

| Bill | Calculation | Rahul’s share | Repaid | Still due |
| --- | --- | ---: | ---: | ---: |
| Spice Garden | ₹1,600 ÷ 4 | ₹400.00 | ₹0.00 | ₹400.00 |
| Fresh Market | 2 × ₹20 + 2 × ₹35 + ₹450 ÷ 4 | ₹222.50 | ₹100.00 | ₹122.50 |
| **Total** | | **₹622.50** | **₹100.00** | **₹522.50** |

The ₹100 repayment applies only to Fresh Market. Once Rahul settles a bill, it leaves his outstanding list and stays in his history with the original calculation and repayments.

## Separate design prototype

The following features have been explored in a browser prototype outside this repository. The commands above run only the calculation demo.

- Split expenses by quantity, selected participants or fixed amounts. Allocate discounts, tax and delivery charges.
- Scan a sample receipt locally, review extracted prices and assign items.
- Search spending history, inspect earlier bill versions, dispute a share and download monthly statements.
- Simulate full, partial and failed payments across two screens. The prototype moves no money.

## Android and web roadmap

1. **Personal tracking** — Start as a guest, keep records on the device and set separate repayment and collection limits.
2. **Payment review** — With optional Android notification access, suggest eligible transactions for review. Choose Personal, Split bill or Later.
3. **Shared bills** — Use an account to exchange requests, review individual shares, dispute errors and synchronize confirmed balances.
4. **Automatic settlement** — Update both participants after a supported payment provider verifies the matching transfer. Pending or failed payments leave the debt open. Duplicate confirmations must never count twice. Outside payments need reliable matching or recipient confirmation.

## Privacy and security

Use fictional data during development. Never include bank statements, real receipts, contact lists, OTPs, UPI PINs, credentials or signing keys in commits, issues or screenshots. The current command-line demo does not read notifications, connect to banks or store transactions.

Read the [privacy notes](PRIVACY.md) and [threat model](THREAT_MODEL.md). [Report a vulnerability privately](https://github.com/Ashkannnn-glitch/DutchKaro/security/advisories/new) and follow the [security policy](SECURITY.md).

## Contributing

Read [CONTRIBUTING.md](CONTRIBUTING.md), work on a feature branch and open a pull request. Include [tests](apps/web/split.test.mjs) for changes to money calculations and run the test command above before submitting.

## License

DutchKaro is licensed under the [GNU Affero General Public License v3.0 only](LICENSE).

SPDX-License-Identifier: AGPL-3.0-only
