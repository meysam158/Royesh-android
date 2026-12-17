# Royesh Iran-first monetization

## Product rules
- Core habit tracking, reminders, Growth Center, and basic offline coach remain free.
- VIP removes every ad and unlocks advanced reports, deeper trend analysis, structured growth programs, and extra personalization.
- No interstitial ads during habit check-in, journaling, focus sessions, or coach conversations.
- Rewarded video is opt-in. Rewards are granted only from the ad SDK's verified completion callback.
- Never grant VIP from a local toggle, client-side button, or unverified receipt.

## Store products
Register the same product identifiers in both store consoles:
- `royesh_vip_monthly`
- `royesh_vip_quarterly`
- `royesh_vip_yearly`

Prices must be queried from the active store at runtime, not hardcoded in Toman.

## Integration design
- Cafe Bazaar: official Poolakey SDK.
- Myket: official Myket Billing Client SDK.
- Use separate store build variants, each with its own public key and billing configuration.
- Verify purchase signatures and restore owned purchases on startup and on user request.
- Persist only verified entitlement state. Re-check subscription status/expiry; do not trust a permanent local boolean.

## Advertising
- Integrate one Iranian ad network after the publisher account and app/placement IDs exist.
- Start with opt-in rewarded video. Consider a small banner only on non-critical screens after measuring retention.
- VIP users must not initialize or request ad placements.
- The app remains usable when ads are unavailable or the network is offline.

## Publisher setup required
1. Create Royesh in Cafe Bazaar and Myket developer consoles.
2. Register all three subscription products in both stores with matching IDs, terms, and prices.
3. Supply the Bazaar and Myket RSA public keys through local Gradle properties or CI secrets. Never commit private signing keys.
4. Create an ad-network publisher account and provide app/placement IDs.
5. Test successful, cancelled, pending, expired, refunded, and restored purchases for each store.

## Current implementation boundary
The app contains a Persian VIP information screen and a navigation entry from Growth Center. Checkout and ad playback are deliberately not faked: live store keys, product registrations, and ad placement IDs are publisher-owned configuration and must be supplied before enabling them.
