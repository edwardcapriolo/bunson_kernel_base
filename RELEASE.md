# Bunson Release Process

## Prerequisites

Install GPG and create or import a signing key. The public key must be
available from a recognized OpenPGP keyserver for Maven Central validation.

```bash
gpg --full-generate-key
gpg --list-secret-keys --keyid-format LONG
gpg --keyserver keys.openpgp.org --send-key KEY_ID
```

Sonatype must also have the `io.teknek` namespace verified before publishing.

## Versioning

Normal development builds use `2.0-SNAPSHOT` by default. Release versions are
provided explicitly and must not contain `-SNAPSHOT`:

```bash
RELEASE_VERSION=2.0.0
```

## Local Verification

GPG is not required for normal development or local Maven installation:

```bash
./gradlew clean install
```

To create an unsigned diagnostic bundle without a GPG key:

```bash
./gradlew releaseBundle \
  -PreleaseVersion="$RELEASE_VERSION" \
  -Dgpg.skip=true
```

Do not upload an unsigned bundle to Sonatype.

## Create The Signed Bundle

Run this with the signing key available to `gpg`:

```bash
./gradlew releaseBundle -PreleaseVersion="$RELEASE_VERSION"
```

The output is:

```text
build/distributions/bunson-maven-$RELEASE_VERSION.zip
```

The bundle contains the Maven repository layout for:

- `bunson-kernel-base-api`
- `bunson-kernel-base`
- `bunson-kernel-base-test`
- `bunson-runtimetools`

Each artifact includes its POM, main JAR, sources JAR, Javadoc JAR, checksums,
Gradle metadata, and detached GPG signatures.

## Inspect The Bundle

```bash
unzip -l "build/distributions/bunson-maven-$RELEASE_VERSION.zip"
unzip -l "build/distributions/bunson-maven-$RELEASE_VERSION.zip" | grep '\.asc$'
```

The second command must list signature files before uploading.

## Upload To Sonatype

Set a Sonatype Central Portal user token, then upload the bundle for manual
review:

```bash
export SONATYPE_TOKEN='your-central-portal-token'

curl --fail-with-body \
  --request POST \
  --header "Authorization: Bearer $SONATYPE_TOKEN" \
  --upload-file "build/distributions/bunson-maven-$RELEASE_VERSION.zip" \
  "https://central.sonatype.com/api/v1/publisher/upload?publishing_type=USER_MANAGED"
```

After Sonatype validates the deployment, review and release it from the
Central Portal.
