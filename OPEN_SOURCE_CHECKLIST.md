# Open Source Release Checklist

Use this checklist before publishing a new revision of this repository.

## Licensing

- Confirm that repository metadata and build integration changes remain under
  the BSD 3-Clause License.
- Confirm that no QNX SDP headers, libraries, binaries, or license files are
  committed to the repository.
- Keep recipes that consume external QNX artifacts marked with the appropriate
  package license metadata such as `CLOSED`.

## Sensitive Data

- Remove personal license paths, customer names, internal hostnames, and local
  filesystem paths from tracked files.
- Review new configuration defaults for embedded usernames, email addresses, or
  tokens.
- Check commit messages for confidential project names or references.

## Documentation

- Update the top-level README if supported targets, setup steps, or licensing
  assumptions changed.
- Keep layer-specific READMEs aligned with the repository license policy.
- Document any required external dependencies that are not redistributed here.

## Verification

- Review `git diff --stat` to make sure only intended files are included.
- Review `git log --oneline` for public-facing commit quality.
- Run a representative build or parse check before tagging a release.
