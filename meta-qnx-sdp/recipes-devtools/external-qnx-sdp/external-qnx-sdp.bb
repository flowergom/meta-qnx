# SPDX-FileCopyrightText: Copyright (c) 2025 Minjae Kim
# SPDX-License-Identifier: BSD-3-Clause

SUMMARY = "Support QNX SDP for yocto build system"
AUTHOR = "Minjae Kim"
SECTION = "QNX SDP toolchain for QNX"

LICENSE = "CLOSED"

INHIBIT_DEFAULT_DEPS = "1"
INHIBIT_PACKAGE_STRIP = "1"
INHIBIT_PACKAGE_DEBUG_SPLIT = "1"

SRC_URI = "file://SUPPORTED"

PROVIDES += "\
        linux-libc-headers \
        virtual/${TARGET_PREFIX}gcc \
        virtual/${TARGET_PREFIX}g++ \
        virtual/${TARGET_PREFIX}gcc-initial \
        virtual/${TARGET_PREFIX}binutils \
        virtual/${TARGET_PREFIX}libc-for-gcc \
        virtual/${TARGET_PREFIX}compilerlibs \
        virtual/libc \
        glibc \
        glibc-dev \
        libc-mtrace \
        gcc-runtime \
        libgcc \
        libgomp \
        libgomp-dev \
        libgomp-staticdev \
        libquadmath \
        libquadmath-dev \
        libquadmath-staticdev \
        virtual/linux-libc-headers \
        virtual/libc-locale \
"

PV = "${EAT_VER_MAIN}"

BINV = "${EAT_VER_GCC}"

TARGET_SDP_ARCH ?= "${TARGET_ARCH}"

do_install() {
        install -d ${D}${base_libdir}  # /lib
        install -d ${D}${bindir}       # /usr/bin
        install -d ${D}${libdir}       # /usr/lib
        install -d ${D}${includedir}   # /usr/include
        install -d ${D}/include        # /include
        install -d ${D}${libdir}/gcc/${EAT_VER_GCC}
        install -d ${D}${libdir}/${TARGET_SYS}/${EAT_VER_GCC} #/usr/lib/target_sys/gccversion/
        install -d ${D}${libdir}/gcc/${TARGET_SYS}/${EAT_VER_GCC} #/usr/lib/gcc/target_sys/gccversion/
        install -d ${D}${includedir}/gcc/${EAT_VER_GCC}
        CP_ARGS="-Prf --preserve=mode,timestamps --no-preserve=ownership"
        # Copy GNU Standard C++ libraries from SDP to /lib
        cp ${CP_ARGS} ${EXTERNAL_TOOLCHAIN}/target/${QNX_VERSION}/${TARGET_SDP_ARCH}/${EAT_LIBDIR}/libstdc++.so.*      ${D}${base_libdir}
        cp ${CP_ARGS} ${EXTERNAL_TOOLCHAIN}/target/${QNX_VERSION}/${TARGET_SDP_ARCH}/${EAT_LIBDIR}/libc.so.*           ${D}${base_libdir}
        cp ${CP_ARGS} ${EXTERNAL_TOOLCHAIN}/target/${QNX_VERSION}/${TARGET_SDP_ARCH}/${EAT_LIBDIR}/libm.so.*           ${D}${base_libdir}
        cp ${CP_ARGS} ${EXTERNAL_TOOLCHAIN}/target/${QNX_VERSION}/${TARGET_SDP_ARCH}/${EAT_LIBDIR}/libgomp.so.*        ${D}${base_libdir}
        cp ${CP_ARGS} ${EXTERNAL_TOOLCHAIN}/target/${QNX_VERSION}/${TARGET_SDP_ARCH}/${EAT_LIBDIR}/libgcc*.so.*        ${D}${base_libdir}

        # Copy GNU Standard C++ Static libraries from SDP to /usr/lib/gcc/
        cp ${CP_ARGS} ${EXTERNAL_TOOLCHAIN}/target/${QNX_VERSION}/${TARGET_SDP_ARCH}/${EAT_LIBDIR}/gcc/${EAT_VER_GCC}/libatomic.a    ${D}${libdir}/gcc/${EAT_VER_GCC}/
        cp ${CP_ARGS} ${EXTERNAL_TOOLCHAIN}/target/${QNX_VERSION}/${TARGET_SDP_ARCH}/${EAT_LIBDIR}/gcc/${EAT_VER_GCC}/libgomp.a      ${D}${libdir}/gcc/${EAT_VER_GCC}/
        cp ${CP_ARGS} ${EXTERNAL_TOOLCHAIN}/target/${QNX_VERSION}/${TARGET_SDP_ARCH}/${EAT_LIBDIR}/gcc/${EAT_VER_GCC}/libsupc++.a    ${D}${libdir}/gcc/${EAT_VER_GCC}/

        # Copy GNU Standard C++ Static libraries from SDP to /lib
        cp ${CP_ARGS} ${EXTERNAL_TOOLCHAIN}/target/${QNX_VERSION}/${TARGET_SDP_ARCH}/${EAT_LIBDIR}/libc.a           ${D}${base_libdir}
        cp ${CP_ARGS} ${EXTERNAL_TOOLCHAIN}/target/${QNX_VERSION}/${TARGET_SDP_ARCH}/${EAT_LIBDIR}/libm.a           ${D}${base_libdir}

        # Copy libraries from SDP to /usr/include
        cp ${CP_ARGS} ${EXTERNAL_TOOLCHAIN}/target/${QNX_VERSION}/usr/include/*  ${D}${includedir}

        # Copy libraries from SDP to /usr/bin
        cp ${CP_ARGS} ${EXTERNAL_TOOLCHAIN}/target/${QNX_VERSION}/${TARGET_SDP_ARCH}/usr/bin/getconf* ${D}${bindir}
        cp ${CP_ARGS} ${EXTERNAL_TOOLCHAIN}/target/${QNX_VERSION}/${TARGET_SDP_ARCH}/usr/bin/ldd*     ${D}${bindir}
        cp ${CP_ARGS} ${EXTERNAL_TOOLCHAIN}/target/${QNX_VERSION}/${TARGET_SDP_ARCH}/usr/bin/ldd*     ${D}${bindir}

        ln -sf ../../lib/libc.so.6            ${D}${libdir}/libc.so
        ln -sf ../../lib/libm.so.3            ${D}${libdir}/libm.so
        ln -sf ../../lib/libgomp.so.1         ${D}${libdir}/libgomp.so
        ln -sf ../../lib/libstdc++.so.6       ${D}${libdir}/libstdc++.so
        ln -sf ../../lib/libgcc_s.so.1        ${D}${libdir}/libgcc_s.so

        # remove potential .so duplicates from base_libdir
        rm -f ${D}${base_libdir}/libc.so
        rm -f ${D}${base_libdir}/libm.so
        rm -f ${D}${base_libdir}/libgomp.so
        rm -f ${D}${base_libdir}/libstdc++.so
        rm -f ${D}${base_libdir}/libgcc_s.so
}

# PACKAGES is split up according to the 'source' recipes/includes in OE-core
# Stylistic differences are kept to make copy/pasting easier.

# From gcc-runtime.inc
PACKAGES =+ "\
    libstdc++ \
    libstdc++-precompile-dev \
    libstdc++-dbg \
    libstdc++-dev \
    libstdc++-staticdev \
    libgomp \
    libgomp-dev \
    libgomp-staticdev \
    libatomic-staticdev \
    libquadmath \
    libquadmath-dev \
    libquadmath-staticdev \
 "

# libgcc.inc uses ${PN}, so replace that

PACKAGES += "\
    libgcc \
    libgcc-dev \
    libgcc-dbg \
"

# ... and the leftovers
PACKAGES =+ "\
    linux-libc-headers \
    linux-libc-headers-dev \
"

# Re-order PACKAGES list in order to shift ${PN}-dev towards the end as
# it is meant to pick up remaining dev libraries and headers that aren't
# picked up by other packages. And since some static libraries needs to
# be packaged in ${PN}-dev, so we need to keep ${PN}-staticdev later in
# order.

PACKAGES := "${@oe.utils.str_filter_out('${PN}-dev', '${PACKAGES}', d)}"
PACKAGES := "${@oe.utils.str_filter_out('${PN}-staticdev', '${PACKAGES}', d)}"
PACKAGES += "\
    ${PN}-dev \
    ${PN}-staticdev \
"

INSANE_SKIP:${PN}-dbg = "staticdev"
INSANE_SKIP:libstdc++ += "ldflags"
INSANE_SKIP:libgcc += "ldflags dev-deps"
INSANE_SKIP:libgcc-dev += "staticdev"
INSANE_SKIP:libstdc++ += "ldflags dev-deps"
INSANE_SKIP:libatomic += "ldflags"
INSANE_SKIP:libgomp += "ldflags"
INSANE_SKIP:gdbserver += "ldflags"

# OE-core has literally listed 'glibc' in LIBC_DEPENDENCIES :/
RPROVIDES:${PN} = "glibc rtld(GNU_HASH)"
# Add runtime provides for the other libc* packages as well
RPROVIDES:${PN}-dev = "glibc-dev"
RPROVIDES:${PN}-doc = "glibc-doc"
RPROVIDES:${PN}-dbg = "glibc-dbg"
RPROVIDES:${PN}-pic = "glibc-pic"
RPROVIDES:${PN}-utils = "glibc-utils"

FILES:${PN} += "\
    ${includedir}/* \
    ${libdir}/gcc/${TARGET_SYS} \
    ${libdir}/gcc/${EAT_VER_GCC}/*.so.* \
    ${libdir}/${TARGET_SYS}/${EAT_VER_GCC} \
"

FILES:glibc = "\
     ${base_libdir}/libc.so.* \
     ${base_libdir}/libm.so.* \
"
FILES:glibc-dev = "\
     ${libdir}/libc.so \
     ${libdir}/libm.so \
"
# include python debugging scripts
FILES:gcc-runtime-dbg += "\
    ${libdir}/libstdc++.so.*-gdb.py \
"

FILES:libstdc++ = "${libdir}/libstdc++.so.*"
SUMMARY:libstdc++ = "GNU standard C++ library"
FILES:libstdc++-dev = "\
    /include/c++ \
    ${includedir}/c++/ \
    ${libdir}/libstdc++.so \
"
# GNU standard C++ library - development files

SUMMARY:libstdc++-dev = "GNU standard C++ library - development files"

FILES:libstdc++-staticdev = "\
    ${libdir}/gcc/${EAT_VER_GCC}/libsupc++.a \
"

FILES:libstdc++-precompile-dev = "${includedir}/c++/${EAT_VER_GCC}/${TARGET_SYS}/bits/"
SUMMARY:libstdc++-precompile-dev = "GNU standard C++ library - precompiled header files"

# GNU quad-precision math library
SUMMARY:libquadmath = "GNU quad-precision math library"

SUMMARY:libquadmath-dev = "GNU quad-precision math library - development files"
FILES:libquadmath-dev = " \
    ${libdir}/libquadmath.so \
"
SUMMARY:libquadmath-staticdev = "GNU quad-precision math library - static development files"
FILES:libquadmath-staticdev = " \
    ${libdir}/gcc/${EAT_VER_GCC}/libquadmath.a \
"

# GNU OpenMP parallel programming library
SUMMARY:libgomp = "GNU OpenMP parallel programming library"
FILES:libgomp = " \
    ${libdir}/libgomp*${SOLIBS} \
"
SUMMARY:libgomp-dev = "GNU OpenMP parallel programming library - development files"

FILES:libgomp-dev = " \
    ${libdir}/gcc/${EAT_VER_GCC}/libgomp.so \
"
SUMMARY:libgomp-staticdev = "GNU OpenMP parallel programming library - static development files"
FILES:libgomp-staticdev = " \
    ${libdir}/gcc/${EAT_VER_GCC}/libgomp.a \
"
# From libgcc.inc:
FILES:libgcc = "${libdir}/libgcc_s.so.1"

FILES:libgcc-dev = "\
    ${libdir}/libgcc*.so \
"
SUMMARY:libatomic-staticdev = "GNU C++11 atomics support library - static development files"
FILES:libatomic-staticdev = " \
    ${libdir}/gcc/${EAT_VER_GCC}/libatomic.a \
"
EAT_VER_MAIN ??= ""

python () {
    if not d.getVar("EAT_VER_MAIN", False):
        raise bb.parse.SkipPackage("External QNX SDP not configured (EAT_VER_MAIN not set).")
    if d.getVar('TCLIBC', True) != "glibc":
        raise bb.parse.SkipPackage("incompatible with %s" % d.getVar('TCLIBC', True))
}

RPROVIDES:${PN} = "libc++.so.1()(64bit)"
INSANE_SKIP:${PN} = "installed-vs-shipped"
