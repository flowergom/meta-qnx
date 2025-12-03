# SPDX-FileCopyrightText: Copyright (c) 2025 Minjae Kim
# SPDX-License-Identifier: BSD-3-Clause
#
# Configuration to use an external QNX SDP toolchain
#
# AUTHOR = "Minjae Kim"

EXTERNAL_TOOLCHAIN ?= "~/sdp/qnx800"
EAT_TARGET_SYS ?= "${@ 'nto${TARGET_ARCH}' if os.path.exists('${EXTERNAL_TOOLCHAIN}/host/linux/${BUILD_ARCH}/usr/bin/nto${TARGET_ARCH}-gcc') else 'nto-${TARGET_ARCH}'}"
TARGET_PREFIX = "${EAT_TARGET_SYS}-"

EAT_LIBDIR = "lib"

GCCMULTILIB_forcevariable = "--disable-multilib"
IMAGE_LINGUAS_forcevariable = ""

# Blacklist toolchain recipes as a belt-and-suspenders way to use the external toolchain
SKIP_RECIPE[glibc] = "Using external toolchain"
SKIP_RECIPE[libgcc] = "Using external toolchain"
SKIP_RECIPE[gcc-cross] = "Using external toolchain"
SKIP_RECIPE[gcc-cross-aarch64] = "Using external toolchain"
SKIP_RECIPE[gcc-cross-x86_64] = "Using external toolchain"
SKIP_RECIPE[gcc-runtime] = "Using external toolchain"
SKIP_RECIPE[gcc-sanitizers] = "Using external toolchain"

PREFERRED_PROVIDER_linux-libc-headers = "external-qnx-sdp"
PREFERRED_PROVIDER_linux-libc-headers-dev = "external-qnx-sdp"
PREFERRED_PROVIDER_virtual/${TARGET_PREFIX}gcc = "external-qnx-sdp"
PREFERRED_PROVIDER_virtual/${TARGET_PREFIX}gcc-initial = "external-qnx-sdp"
PREFERRED_PROVIDER_virtual/${TARGET_PREFIX}g++ = "external-qnx-sdp"
PREFERRED_PROVIDER_virtual/${TARGET_PREFIX}binutils = "external-qnx-sdp"
PREFERRED_PROVIDER_virtual/${TARGET_PREFIX}libc-for-gcc = "external-qnx-sdp"

PREFERRED_PROVIDER_glibc = "external-qnx-sdp"
PREFERRED_PROVIDER_libgcc = "external-qnx-sdp"
PREFERRED_PROVIDER_virtual/libc = "external-qnx-sdp"
PREFERRED_PROVIDER_virtual/libc-locale = "external-qnx-sdp"
PREFERRED_PROVIDER_virtual/libintl = "external-qnx-sdp"
PREFERRED_PROVIDER_virtual/libiconv = "external-qnx-sdp"
PREFERRED_PROVIDER_virtual/linux-libc-headers = "external-qnx-sdp"

TOOLCHAIN_OPTIONS = " --sysroot=${STAGING_DIR_HOST}"

ENABLE_BINARY_LOCALE_GENERATION = "0"
GLIBC_INTERNAL_USE_BINARY_LOCALE = "precompiled"
LIBCOVERRIDE = "_libc-glibc"
LIBC_DEPENDENCIES:remove = "glibc-gconv-cp1252 glibc-gconv-ibm850 glibc-gconv-iso8859-1 glibc-gconv-iso8859-15 glibc-localedata-i18n"

ERROR_QA[type] ?= "list"
python toolchain_metadata_setup () {
    import subprocess
    if not isinstance(e, bb.event.ConfigParsed):
        return

    d = e.data
    l = d.createCopy()
    l.finalize()
    oe_import(l)

    external_toolchain = l.getVar('EXTERNAL_TOOLCHAIN', True)
    if not external_toolchain or external_toolchain == 'UNDEFINED':
        bb.fatal("Error: EXTERNAL_TOOLCHAIN must be set to the path to your arm toolchain")

    if not os.path.exists(external_toolchain):
        bb.fatal("Error: EXTERNAL_TOOLCHAIN path '%s' does not exist" % external_toolchain)

    # The external toolchain may not have been built with the oe-core preferred
    # gnu hash setting, so ensure that the corresponding sanity check is not an error.
    error_qa = oe.data.typed_value('ERROR_QA', l)
    if 'ldflags' in error_qa:
        error_qa.remove('ldflags')
        d.setVar('ERROR_QA', ' '.join(error_qa))
}
addhandler toolchain_metadata_setup

def populate_toolchain_links(d):
    import errno
    import os
    from glob import glob

    d = d.createCopy()
    d.finalize()

    pattern = bb.data.expand('${EXTERNAL_TOOLCHAIN}/host/linux/${TARGET_PREFIX}*', d)
    files = glob(pattern)
    if not files:
        bb.fatal("Unable to populate toolchain binary symlinks")

    bindir = d.getVar('STAGING_BINDIR_TOOLCHAIN', True)
    bb.mkdirhier(bindir)
    for f in files:
        base = os.path.basename(f)
        newpath = os.path.join(bindir, base)
        try:
            os.symlink(f, newpath)
        except OSError as exc:
            if exc.errno == errno.EEXIST:
                break
            bb.fatal("Unable to populate toolchain binary symlink for %s: %s" % (newpath, exc))


require conf/distro/include/external-sdp-toolchain-versions.inc
