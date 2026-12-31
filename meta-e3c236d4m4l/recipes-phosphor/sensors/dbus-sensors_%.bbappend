PACKAGECONFIG:remove = " \
    exitairtempsensor \
    external \
    intrusionsensor \
    ipmbsensor \
    mcutempsensor \
    nvmesensor \
"
# No PMBus power supplies on e3c236d4m4l
PACKAGECONFIG:remove:e3c236d4m4l = "psusensor"

FILESEXTRAPATHS:prepend:e3c236d4m4l := "${THISDIR}/${PN}:"
SRC_URI:append:e3c236d4m4l = " \
    file://0001-hwmontempsensor-Add-NCT6791.patch \
    file://0002-Avoid-io_uring-on-ARMv5-VIVT-cache.patch \
    "
