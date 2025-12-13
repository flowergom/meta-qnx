inherit cmake

TOOLCHAIN_FILE = "${TOPDIR}/../sources/meta-qnx/meta-qnx-sdp/conf/distro/include/cmake/toolchain-${TARGET_ARCH}.cmake"

EXTRA_OECMAKE +=" \
    -DCMAKE_TOOLCHAIN_FILE=${TOOLCHAIN_FILE} \
    -DBUILD_TARGET=qemu \
    -DCMAKE_CXX_STANDARD=17 \
    -DQNX_BUILD_ALL_TESTS=FALSE \
    -DQNX_BUILD_USING_CMAKE=ON \
"
