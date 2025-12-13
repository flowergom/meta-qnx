# SPDX-FileCopyrightText: Copyright (c) 2025 Minjae Kim
# SPDX-License-Identifier: BSD-3-Clause

SUMMARY = "Support QNX image building tools for yocto build system"
AUTHOR = "Minjae Kim"
SECTION = "QNX SDP toolchain for QNX"

LICENSE = "CLOSED"

inherit native

do_configure[noexec] = "1"
do_compile[noexec] = "1"

do_install() {
    install -d ${D}/${bindir}
    install -d ${D}/${sbindir}
    CP_ARGS="-Prf --preserve=mode,timestamps --no-preserve=ownership"

    # Copy QNX ifs maker
    cp ${CP_ARGS} ${EXTERNAL_TOOLCHAIN}/host/linux/${TARGET_ARCH}/usr/bin/mkxfs* ${D}${bindir}
    cp ${CP_ARGS} ${EXTERNAL_TOOLCHAIN}/host/linux/${TARGET_ARCH}/usr/bin/mkifs* ${D}${bindir}

    # Copy QNX Disk image maker
    cp ${CP_ARGS} ${EXTERNAL_TOOLCHAIN}/host/linux/${TARGET_ARCH}/usr/bin/diskimage* ${D}${bindir}

    # Copy QNX image maker
    cp ${CP_ARGS} ${EXTERNAL_TOOLCHAIN}/host/linux/${TARGET_ARCH}/usr/bin/mkqnx6fsimg ${D}${bindir}

}
