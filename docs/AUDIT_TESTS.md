# Let's Play Audit Checklist & Test Commands

This checklist is written for Windows PowerShell. Run the setup once, then work
through each audit question in order. The API uses HTTP by default; HTTPS is
tested separately in Security section 4.

The commands use `Invoke-RestMethod` for successful JSON requests. When an
error status must be visible, JSON is piped to `curl.exe --data-binary '@-'`.
This avoids Windows PowerShell 5.1 breaking JSON into separate command-line
arguments.

## Setup

### Terminal 1: start MongoDB, verify, and run the API

Stop any previously running Let's Play JAR with `Ctrl+C`, then run:

```powershell
Set-Location C:\Users\User\Desktop\lets-play
docker compose up --detach --wait

$env:MONGODB_URI = 'mongodb://localhost:27017/lets_play_test'
Remove-Item Env:JWT_SECRET -ErrorAction SilentlyContinue
.\mvnw.cmd clean verify

$env:MONGODB_URI = 'mongodb://localhost:27017/lets_play'
$env:JWT_SECRET = 'local-secret-at-least-32-characters-long'
java -jar .\target\lets-play-0.0.1-SNAPSHOT.jar
```

**Expected:** Maven reports `BUILD SUCCESS`, then the application log eventually
contains `Started LetsPlayApplication`. Leave this terminal running.

### Terminal 2: create disposable audit identities

Run all remaining HTTP commands from a second PowerShell terminal:

```powershell
Set-Location C:\Users\User\Desktop\lets-play
$baseUrl = 'http://localhost:8080'
$suffix = [guid]::NewGuid().ToString('N')
$password = 'AuditPassword123!'

$userEmail = "audit-user-$suffix@example.com"
$otherEmail = "audit-other-$suffix@example.com"
$adminEmail = "audit-admin-$suffix@example.com"

$userBody = @{ name = 'Audit User'; email = $userEmail; password = $password } | ConvertTo-Json -Compress
$otherBody = @{ name = 'Other Audit User'; email = $otherEmail; password = $password } | ConvertTo-Json -Compress
$adminBody = @{ name = 'Audit Admin'; email = $adminEmail; password = $password } | ConvertTo-Json -Compress

$user = Invoke-RestMethod -Method POST -Uri "$baseUrl/users" -ContentType 'application/json' -Body $userBody
$other = Invoke-RestMethod -Method POST -Uri "$baseUrl/users" -ContentType 'application/json' -Body $otherBody
$admin = Invoke-RestMethod -Method POST -Uri "$baseUrl/users" -ContentType 'application/json' -Body $adminBody

$userId = $user.id
$otherId = $other.id
$adminId = $admin.id
```

Public registration deliberately creates only the `user` role. For the audit,
promote the unique disposable admin record directly in the local database:

```powershell
$promoteAdmin = "r=db.users.updateOne({email:'$adminEmail'},{`$set:{role:'admin'}});quit(r.matchedCount===1?0:2)"
docker compose exec -T mongodb mongosh lets_play --quiet --eval $promoteAdmin
```

This is test-fixture preparation, not a public admin-creation feature.

Log in without printing the token values:

```powershell
$userLogin = @{ email = $userEmail; password = $password } | ConvertTo-Json -Compress
$otherLogin = @{ email = $otherEmail; password = $password } | ConvertTo-Json -Compress
$adminLogin = @{ email = $adminEmail; password = $password } | ConvertTo-Json -Compress

$userToken = (Invoke-RestMethod -Method POST -Uri "$baseUrl/auth/login" -ContentType 'application/json' -Body $userLogin).accessToken
$otherToken = (Invoke-RestMethod -Method POST -Uri "$baseUrl/auth/login" -ContentType 'application/json' -Body $otherLogin).accessToken
$adminToken = (Invoke-RestMethod -Method POST -Uri "$baseUrl/auth/login" -ContentType 'application/json' -Body $adminLogin).accessToken
```

---

## Functional

### 0. Does the application run and respond to API requests?

```powershell
Test-NetConnection 127.0.0.1 -Port 8080
curl.exe -s -o NUL -w "Status: %{http_code}`n" "$baseUrl/products"
```

**Expected:** `TcpTestSucceeded: True` and HTTP `200`.

---

### 0b. Are all CRUD operations correctly implemented for Users and Products?

#### Users CRUD

The setup already tested **Create** with `POST /users` and stored `$userId`.

```powershell
# READ one User as that User
Invoke-RestMethod -Method GET -Uri "$baseUrl/users/$userId" `
    -Headers @{ Authorization = "Bearer $userToken" }

# READ all Users as an admin
Invoke-RestMethod -Method GET -Uri "$baseUrl/users" `
    -Headers @{ Authorization = "Bearer $adminToken" }

# UPDATE the User
$updatedUserEmail = "audit-user-updated-$suffix@example.com"
$userUpdateBody = @{ name = 'Updated Audit User'; email = $updatedUserEmail } | ConvertTo-Json -Compress
Invoke-RestMethod -Method PUT -Uri "$baseUrl/users/$userId" `
    -Headers @{ Authorization = "Bearer $userToken" } `
    -ContentType 'application/json' -Body $userUpdateBody
```

User **Delete** is tested after the ownership scenario because owned Products
must block User deletion.

#### Products CRUD

```powershell
# CREATE
$productBody = @{
    name = 'Audit Product'
    description = 'Product created during the audit'
    price = 19.99
} | ConvertTo-Json -Compress

$product = Invoke-RestMethod -Method POST -Uri "$baseUrl/products" `
    -Headers @{ Authorization = "Bearer $userToken" } `
    -ContentType 'application/json' -Body $productBody
$productId = $product.id

# READ list and single Product anonymously
Invoke-RestMethod -Method GET -Uri "$baseUrl/products"
Invoke-RestMethod -Method GET -Uri "$baseUrl/products/$productId"

# UPDATE as owner
$productUpdateBody = @{
    name = 'Updated Audit Product'
    description = 'Updated by its owner'
    price = 29.99
} | ConvertTo-Json -Compress

Invoke-RestMethod -Method PUT -Uri "$baseUrl/products/$productId" `
    -Headers @{ Authorization = "Bearer $userToken" } `
    -ContentType 'application/json' -Body $productUpdateBody

# DELETE as owner
curl.exe -s -o NUL -w "Status: %{http_code}`n" -X DELETE `
    "$baseUrl/products/$productId" -H "Authorization: Bearer $userToken"
```

**Expected:** `201` Create, `200` Read/Update and `204` Delete for both
resources.

---

### 0c. Is Product ownership enforced correctly?

```powershell
$ownedProductBody = @{
    name = 'Owned Product'
    description = 'Ownership audit'
    price = 39.99
} | ConvertTo-Json -Compress

$ownedProduct = Invoke-RestMethod -Method POST -Uri "$baseUrl/products" `
    -Headers @{ Authorization = "Bearer $userToken" } `
    -ContentType 'application/json' -Body $ownedProductBody
$ownedProductId = $ownedProduct.id
$ownedProduct | ConvertTo-Json
```

**Expected:** `userId` equals `$userId`; ownership comes from the JWT, not
client JSON.

Another User cannot update or delete it:

```powershell
$forbiddenUpdate = @{
    name = 'Hijacked Product'
    description = 'This must not be saved'
    price = 999.99
} | ConvertTo-Json -Compress

$forbiddenUpdate | curl.exe -s -o NUL -w "Update status: %{http_code}`n" `
    -X PUT "$baseUrl/products/$ownedProductId" `
    -H 'Content-Type: application/json' `
    -H "Authorization: Bearer $otherToken" --data-binary '@-'

curl.exe -s -o NUL -w "Delete status: %{http_code}`n" `
    -X DELETE "$baseUrl/products/$ownedProductId" `
    -H "Authorization: Bearer $otherToken"
```

**Expected:** `403`, `403`. Confirm the denied update did not mutate the Product:

```powershell
Invoke-RestMethod -Method GET -Uri "$baseUrl/products/$ownedProductId"
```

An admin can update another User's Product:

```powershell
$productUpdateBody | curl.exe -s -o NUL -w "Admin update: %{http_code}`n" `
    -X PUT "$baseUrl/products/$ownedProductId" `
    -H 'Content-Type: application/json' `
    -H "Authorization: Bearer $adminToken" --data-binary '@-'
```

**Expected:** `200`; `userId` remains `$userId`.

---

### 0d. Does authentication work and do operations respect roles?

```powershell
curl.exe -s -o NUL -w "No token: %{http_code}`n" "$baseUrl/users"
curl.exe -s -o NUL -w "User token: %{http_code}`n" "$baseUrl/users" `
    -H "Authorization: Bearer $userToken"
curl.exe -s -o NUL -w "Admin token: %{http_code}`n" "$baseUrl/users" `
    -H "Authorization: Bearer $adminToken"
curl.exe -s -o NUL -w "Public Products: %{http_code}`n" "$baseUrl/products"
```

**Expected:** `401`, `403`, `200`, `200`.

```powershell
curl.exe -s -o NUL -w "Malformed token: %{http_code}`n" "$baseUrl/users" `
    -H 'Authorization: Bearer definitely-not-a-jwt'

$wrongLogin = @{ email = $otherEmail; password = 'WrongPassword999!' } | ConvertTo-Json -Compress
$wrongLogin | curl.exe -s -i -X POST "$baseUrl/auth/login" `
    -H 'Content-Type: application/json' --data-binary '@-'
```

**Expected:** `401` in both cases. The login message is generic.

---

### 0e. Are exceptions handled with appropriate HTTP codes and messages?

```powershell
# Missing User
$missingUserBody = @{ name = 'Missing User'; email = "missing-$suffix@example.com" } | ConvertTo-Json -Compress
$missingUserBody | curl.exe -s -i -X PUT `
    "$baseUrl/users/000000000000000000000000" `
    -H 'Content-Type: application/json' `
    -H "Authorization: Bearer $adminToken" --data-binary '@-'

# Missing Product
curl.exe -s -i "$baseUrl/products/000000000000000000000000"

# Malformed JSON
'{ this is not valid json' | curl.exe -s -i -X POST "$baseUrl/products" `
    -H 'Content-Type: application/json' `
    -H "Authorization: Bearer $userToken" --data-binary '@-'

# Duplicate email
$otherBody | curl.exe -s -i -X POST "$baseUrl/users" `
    -H 'Content-Type: application/json' --data-binary '@-'
```

**Expected:** `404`, `404`, `400`, `409`; never `5XX`. Error responses use
`application/problem+json` with safe `title`, `status`, and `detail` fields.

Test the approved User deletion conflict:

```powershell
curl.exe -s -i -X DELETE "$baseUrl/users/$userId" `
    -H "Authorization: Bearer $userToken"
```

**Expected:** `409`; the User and `$ownedProductId` both remain.

```powershell
curl.exe -s -o NUL -w "Product delete: %{http_code}`n" -X DELETE `
    "$baseUrl/products/$ownedProductId" -H "Authorization: Bearer $userToken"
curl.exe -s -o NUL -w "User delete: %{http_code}`n" -X DELETE `
    "$baseUrl/users/$userId" -H "Authorization: Bearer $userToken"
```

**Expected:** `204`, then `204`.

---

### 0f. Is `GET /products` accessible without authentication?

```powershell
curl.exe -s -o NUL -w "Status: %{http_code}`n" "$baseUrl/products"
```

**Expected:** `200` with no `Authorization` header.

---

## Security

### 1. Are passwords hashed and salted?

Use a database-side boolean check so the hash itself is not printed:

```powershell
$passwordCheck = "u=db.users.findOne({email:'$otherEmail'});printjson({found:Boolean(u),bcrypt:Boolean(u&&typeof(u.password)==='string'&&u.password.startsWith('{bcrypt}')),notPlaintext:Boolean(u&&u.password!=='$password')})"
docker compose exec -T mongodb mongosh lets_play --quiet --eval $passwordCheck
```

**Expected:** `found`, `bcrypt`, and `notPlaintext` are all `true`. BCrypt embeds
a random salt in each encoded password.

---

### 2. Is input validated?

```powershell
$invalidUser = @{ name = ''; email = 'not-an-email'; password = 'short' } | ConvertTo-Json -Compress
$invalidUser | curl.exe -s -i -X POST "$baseUrl/users" `
    -H 'Content-Type: application/json' --data-binary '@-'

$invalidProduct = @{ name = ''; description = ''; price = 0 } | ConvertTo-Json -Compress
$invalidProduct | curl.exe -s -i -X POST "$baseUrl/products" `
    -H 'Content-Type: application/json' `
    -H "Authorization: Bearer $otherToken" --data-binary '@-'
```

**Expected:** both return `400` Problem Details with safe field errors.

---

### 2b. Is MongoDB/NoSQL injection prevented?

```powershell
# Objects supplied where the login DTO expects Strings
'{"email":{"$ne":null},"password":{"$ne":null}}' | `
    curl.exe -s -i -X POST "$baseUrl/auth/login" `
    -H 'Content-Type: application/json' --data-binary '@-'

# Operator-looking text remains an ordinary String
$operatorEmail = @{
    name = 'Operator Text'
    email = '{"$ne":null}'
    password = $password
} | ConvertTo-Json -Compress
$operatorEmail | curl.exe -s -i -X POST "$baseUrl/users" `
    -H 'Content-Type: application/json' --data-binary '@-'

$operatorId = [System.Uri]::EscapeDataString('{"$ne":null}')
curl.exe -s -i "$baseUrl/products/$operatorId"
```

**Expected:** `400`, `400`, `404`; never successful authentication/querying and
never `500`.

---

### 3. Is sensitive information protected?

```powershell
Invoke-RestMethod -Method GET -Uri "$baseUrl/users/$otherId" `
    -Headers @{ Authorization = "Bearer $otherToken" } | ConvertTo-Json
```

**Expected:** `id`, `name`, `email`, `role`; no password, hash, or token.

```powershell
curl.exe -s -i "$baseUrl/users/000000000000000000000000" `
    -H "Authorization: Bearer $adminToken"
curl.exe -s -i "$baseUrl/products"
```

**Expected:** safe `404` Problem Details without a stack trace; normal responses
include `X-Content-Type-Options: nosniff` and `X-Frame-Options: DENY`.

Before switching the application to HTTPS, remove the remaining disposable
records through the API:

```powershell
curl.exe -s -o NUL -w "Other User: %{http_code}`n" -X DELETE `
    "$baseUrl/users/$otherId" -H "Authorization: Bearer $adminToken"
curl.exe -s -o NUL -w "Admin: %{http_code}`n" -X DELETE `
    "$baseUrl/users/$adminId" -H "Authorization: Bearer $adminToken"
```

**Expected:** `204`, `204`. The admin is deleted last because its token is
needed to delete the other User.

---

### 4. Is HTTPS enabled?

Stop the HTTP application in Terminal 1 with `Ctrl+C`. Create a disposable
self-signed certificate outside the repository:

```powershell
$keyStore = Join-Path $env:TEMP "lets-play-audit-$([guid]::NewGuid().ToString('N')).p12"
$keyPassword = 'local-only-audit-password'

$keytoolPath = (Get-Command keytool.exe -ErrorAction SilentlyContinue).Source
if ([string]::IsNullOrWhiteSpace($keytoolPath)) {
    $jdkKey = Get-ChildItem 'HKLM:\SOFTWARE\JavaSoft\JDK' | Select-Object -Last 1
    $jdkHome = (Get-ItemProperty $jdkKey.PSPath).JavaHome
    $keytoolPath = Join-Path $jdkHome 'bin\keytool.exe'
}

& $keytoolPath -genkeypair -alias lets-play -keyalg RSA -storetype PKCS12 `
    -keystore $keyStore -storepass $keyPassword -keypass $keyPassword `
    -validity 1 -dname 'CN=localhost' -noprompt

$env:MONGODB_URI = 'mongodb://localhost:27017/lets_play'
$env:JWT_SECRET = 'local-secret-at-least-32-characters-long'
$env:HTTPS_KEYSTORE_PATH = $keyStore
$env:HTTPS_KEYSTORE_PASSWORD = $keyPassword
java -jar .\target\lets-play-0.0.1-SNAPSHOT.jar --spring.profiles.active=https
```

From Terminal 2:

```powershell
curl.exe -k -s -o NUL -w "HTTPS: %{http_code}`n" https://localhost:8443/products
curl.exe -s -o NUL -w "Plain HTTP: %{http_code}`n" http://localhost:8443/products
```

**Expected:** HTTPS returns `200`. Plain HTTP may return `400`, fail, or print
`000`; all three results show that port 8443 expects TLS rather than serving a
normal unencrypted HTTP response. It must not return the API response with `200`
over plain HTTP.

After stopping the HTTPS app with Ctrl+C, remove the disposable certificate.
If this is a different PowerShell window, `$keyStore` will not exist there, so
the command safely locates the certificate in the Windows temporary directory:

```powershell
if ([string]::IsNullOrWhiteSpace($keyStore)) {
    $candidates = @(Get-ChildItem -LiteralPath $env:TEMP -Filter 'lets-play-audit-*.p12' -File |
        Sort-Object LastWriteTime -Descending)

    if ($candidates.Count -ne 1) {
        $candidates | Select-Object FullName, LastWriteTime
        throw 'Could not identify exactly one disposable audit keystore. Set $keyStore to the correct FullName shown above.'
    }

    $keyStore = $candidates[0].FullName
}

$resolvedKeyStore = [System.IO.Path]::GetFullPath($keyStore)
if (-not $resolvedKeyStore.StartsWith($env:TEMP, [System.StringComparison]::OrdinalIgnoreCase) -or
    [System.IO.Path]::GetFileName($resolvedKeyStore) -notlike 'lets-play-audit-*.p12') {
    throw "Refusing to remove an unexpected path: $resolvedKeyStore"
}

Remove-Item -LiteralPath $resolvedKeyStore -Force
```

---

## Code Quality and Standards

### 5. Are `@Document`, `@Id`, and `@Field` used correctly?

Inspect [UserDocument.java](../src/main/java/com/mfoteino/letsplay/user/UserDocument.java)
and [ProductDocument.java](../src/main/java/com/mfoteino/letsplay/product/ProductDocument.java).
They map `users`/`products`, MongoDB IDs, Java `passwordHash` to `password`, and
Java `ownerId` to `userId`.

```powershell
Get-ChildItem .\src\main\java\com\mfoteino\letsplay\user, `
              .\src\main\java\com\mfoteino\letsplay\product -Recurse -Filter *.java |
    Select-String -Pattern '@Document', '@Id', '@Field'

$env:MONGODB_URI = 'mongodb://localhost:27017/lets_play_test'
Remove-Item Env:JWT_SECRET -ErrorAction SilentlyContinue
.\mvnw.cmd '-Dtest=MongoDocumentMappingTests,MongoRepositoryIntegrationTests' test
```

**Expected:** annotations appear on the documents and focused tests pass.

---

### 6. Are controller annotations used correctly?

Inspect [UserController.java](../src/main/java/com/mfoteino/letsplay/user/api/UserController.java),
[ProductController.java](../src/main/java/com/mfoteino/letsplay/product/api/ProductController.java),
and [AuthController.java](../src/main/java/com/mfoteino/letsplay/auth/api/AuthController.java).

```powershell
Get-ChildItem .\src\main\java\com\mfoteino\letsplay\user\api, `
              .\src\main\java\com\mfoteino\letsplay\product\api, `
              .\src\main\java\com\mfoteino\letsplay\auth\api -Recurse -Filter *.java |
    Select-String -Pattern '@RestController', '@RequestMapping', '@GetMapping', `
                          '@PostMapping', '@PutMapping', '@DeleteMapping'

.\mvnw.cmd '-Dtest=UserRegistrationControllerIntegrationTests,UserReadAuthorizationIntegrationTests,UserUpdateAuthorizationIntegrationTests,UserDeletionAuthorizationIntegrationTests,ProductReadIntegrationTests,ProductCreateIntegrationTests,ProductUpdateAuthorizationIntegrationTests,ProductDeletionAuthorizationIntegrationTests' test
```

**Expected:** mappings match `/users`, `/products`, `/auth/login`; tests pass.

---

### 7. Is `@Autowired` used correctly?

The project uses constructor injection, not mutable field injection. Inspect
[UserService.java](../src/main/java/com/mfoteino/letsplay/user/UserService.java),
[UserController.java](../src/main/java/com/mfoteino/letsplay/user/api/UserController.java),
and [ProductService.java](../src/main/java/com/mfoteino/letsplay/product/ProductService.java).

```powershell
Get-ChildItem .\src\main\java -Recurse -Filter *.java |
    Select-String -Pattern '^\s*@Autowired\s*$' -Context 0,2
```

**Expected:** every real annotation is followed by a constructor; dependencies
are held in `final` fields.

---

### 8. Are security annotations used correctly?

Inspect [SecurityConfiguration.java](../src/main/java/com/mfoteino/letsplay/auth/SecurityConfiguration.java),
the two resource controllers, and
[AuthorizationIntegrationTests.java](../src/test/java/com/mfoteino/letsplay/AuthorizationIntegrationTests.java).

```powershell
Get-ChildItem .\src\main\java, .\src\test\java -Recurse -Filter *.java |
    Select-String -Pattern '@EnableWebSecurity', '@EnableMethodSecurity', `
                          '@PermitAll', '@PreAuthorize', '@PostAuthorize'

$env:MONGODB_URI = 'mongodb://localhost:27017/lets_play_test'
Remove-Item Env:JWT_SECRET -ErrorAction SilentlyContinue
.\mvnw.cmd '-Dtest=AuthorizationIntegrationTests,AuthControllerSecurityIntegrationTests,SecretlessSecurityIntegrationTests' test
```

**Expected:** web/method security are enabled; `@PermitAll` marks registration
and Product reads; `@PreAuthorize` checks roles/ownership. `@PostAuthorize` is a
test-only result-ownership demonstration because production mutations should be
rejected before execution. The runtime `401`, `403`, `200`, `200` sequence above
proves the behavior.

---

### 9. Are validation annotations used correctly?

Inspect [UserCreateRequest.java](../src/main/java/com/mfoteino/letsplay/user/api/UserCreateRequest.java),
[UserUpdateRequest.java](../src/main/java/com/mfoteino/letsplay/user/api/UserUpdateRequest.java),
[ProductCreateRequest.java](../src/main/java/com/mfoteino/letsplay/product/api/ProductCreateRequest.java),
and [ProductUpdateRequest.java](../src/main/java/com/mfoteino/letsplay/product/api/ProductUpdateRequest.java).

```powershell
Get-ChildItem .\src\main\java -Recurse -Filter *.java |
    Select-String -Pattern '@NotBlank', '@NotNull', '@Size', '@Email', `
                          '@Positive', '@Valid'

.\mvnw.cmd '-Dtest=ApiDtoValidationTests,ApiErrorHandlingTests' test
```

**Expected:** DTO fields have appropriate constraints, controllers apply
`@Valid`, invalid requests return `400`, and focused tests pass.

---

## Cleanup

The normal sequence already deleted all disposable records through the API. If
the audit was interrupted, remove only its uniquely generated records:

```powershell
$cleanup = "db.products.deleteMany({userId:{`$in:['$userId','$otherId','$adminId']}});db.users.deleteMany({email:{`$in:['$userEmail','$updatedUserEmail','$otherEmail','$adminEmail']}})"
docker compose exec -T mongodb mongosh lets_play --quiet --eval $cleanup
```

Finally stop the app with `Ctrl+C`, then:

```powershell
docker compose down
Remove-Item Env:MONGODB_URI -ErrorAction SilentlyContinue
Remove-Item Env:JWT_SECRET -ErrorAction SilentlyContinue
Remove-Item Env:HTTPS_KEYSTORE_PATH -ErrorAction SilentlyContinue
Remove-Item Env:HTTPS_KEYSTORE_PASSWORD -ErrorAction SilentlyContinue
```

## Evidence limits

- A successful HTTP call proves the running API; MockMvc alone does not prove a
  real port is listening.
- A MongoDB ping proves connectivity, not CRUD or injection safety.
- Annotation searches prove presence; focused tests and requests prove behavior.
- A self-signed HTTPS response proves local TLS, not public certificate trust.
