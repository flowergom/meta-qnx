# QNX sepecific build configuration has been used.
QNX_VERSION ?= "qnx"
QNX_HOST = "${EXTERNAL_TOOLCHAIN}/host/linux/${BUILD_ARCH}"
QNX_TARGET = "${EXTERNAL_TOOLCHAIN}/target/${QNX_VERSION}"
MAKEFLAGS = "-I${EXTERNAL_TOOLCHAIN}/target/${QNX_VERSION}/usr/include"
QNX_SDP_VERSION ?= "qnx800"
QNXLM_LICENSE_FILE ?= ""
QNX_LICENSES_FILE ?= ""
QNX_SHARED_LICENSE_FILE ?= "${HOME}/.qnx/license/licenses"
QNX_CONFIGURATION_EXCLUSIVE ?= "${HOME}/.qnx"

TOOLCHAIN_PATH_ADD = "${QNX_HOST}/usr/bin:${QNX_CONFIGURATION}/bin:${EXTERNAL_TOOLCHAIN}/jre/bin:${EXTERNAL_TOOLCHAIN}/host/common/bin:"
PATH =. "${TOOLCHAIN_PATH_ADD}"

# This is set to make sdp installation read-only (otherwise python will create extra files when you run debuger)
# If you using python for something else and need it, comment out this line
PYTHONDONTWRITEBYTECODE="1"
# This is unset to prevent using python distribution which is not shipped with sdp
unset PYTHONPATH
