# Implementation notes

## What changed and why

- Added `max_redemptions_per_user` to campaigns, with a database default of `2`,
  and explicitly seeded existing campaigns with that value.
- Enforced the limit using redemption history scoped by campaign and user. This
  intentionally counts a redemption even if its voucher is later voided: the
  voucher was still redeemed, and the redemption table is the durable history.
- Made redemption transactional and locked the campaign row while checking and
  writing. This prevents simultaneous requests, including requests handled by
  separate service instances sharing the database, from exceeding the limit or
  losing stock updates.
- Added tests for reaching the limit, staying within it, and scoping it to a
  campaign. Tests run transactionally so each test starts from the seed state.

## Deliberately not changed

- I did not broadly refactor the existing field injection, status strings,
  exception handling, or stats queries. Those are worthwhile cleanup areas but
  are separate from this feature and would make a small take-home change harder
  to review.
- I left the audit call in the redemption flow. In production I would avoid an
  HTTP request while holding a database lock, but changing delivery semantics
  requires a product decision and is beyond this feature's scope.
- I did not add a campaign-management endpoint because none currently exists;
  the limit can be configured through the persisted campaign data.

## With another day

- Move audit delivery to a transactional outbox and process it asynchronously.
- Add database constraints and foreign keys, replace status strings with an
  enum, and add API-level tests including concurrent redemption requests.
- Return meaningful HTTP status codes and a structured error code in addition
  to the current response contract.

## Reflections

### What did you get wrong first, and how did you notice?

My first mental model was a simple count-then-save check. Walking through two
concurrent requests showed that both could observe the same count and pass, so I
made the whole operation transactional and serialized it with a campaign row
lock.

### Which AI suggestion did you reject, and why?

I rejected expanding this into a broad modernization of the service (constructor
injection everywhere, enums, new exception handling, and query optimization).
Those may be good follow-ups, but they increase review surface without being
needed for the requested per-user limit.

### What took you longest?

Deciding the concurrency boundary and the meaning of redemption history took the
most thought. The seed data includes a void voucher with a redemption record, so
using voucher status would let previously redeemed vouchers disappear from the
user's count.
