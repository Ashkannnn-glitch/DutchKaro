# DutchKaro
An early expense-sharing prototype. Run from this directory with Node.js 24 or newer.

    node --test apps/web/split.test.mjs
    node apps/web/demo.mjs

No dependencies or downloads required. The demo uses fictional amounts only.
The first participant is the payer. Any remaining paise go to participants in list order.
Limits trigger once on crossing from below, including equality. Evaluate payables and receivables independently.
The Android client and backend are planned. No banking, storage or messaging integration exists yet.
Before publishing, choose a license, enable private vulnerability reporting and review the staged files.

## License

DutchKaro is licensed under the GNU Affero General Public License v3.0 only.
SPDX-License-Identifier: AGPL-3.0-only

See the LICENSE file for details.
