# Password hashing migration plan

## Current behavior

`LoginForm` currently compares the submitted password directly with the
`users.password` column, and `SignUpForm` stores passwords as plaintext. The
existing column is `VARCHAR(255)`. This Stage 1 change preserves that behavior
so existing credentials are not silently broken; RBAC schema migration and
password hashing are separate database changes.

## Proposed compatible format

Use Java 8's built-in `PBKDF2WithHmacSHA256` via `SecretKeyFactory` and
`PBEKeySpec`, with a new cryptographically random 16-byte salt per account and
a 256-bit derived key. Store a versioned value in the existing column, for
example:

`pbkdf2-sha256$120000$<base64-salt>$<base64-derived-key>`

The value fits in the existing 255-character column. The iteration count should
be benchmarked on the oldest supported workstation before release and stored
in each encoded value so it can be increased later. Verification should use
`MessageDigest.isEqual` for derived-key comparison.

## Existing-account transition

Do not reinterpret plaintext values as hashes. After a successful legacy
plaintext login, rehash that account's password and update the row in a
transaction, or use a separately approved forced-reset process. New passwords
must be hashed before insertion. Keep authentication able to recognize the
versioned hash format during the transition, and remove plaintext verification
only after all accounts have migrated or reset passwords.

This plan does not alter any password or database record.
