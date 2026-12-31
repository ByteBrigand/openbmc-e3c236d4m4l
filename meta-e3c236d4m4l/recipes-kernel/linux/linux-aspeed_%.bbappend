FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"

SRC_URI += " \
    file://e3c236d4m4l.cfg \
    file://aspeed-bmc-asrock-e3c236d4m4l.dts \
    file://0001-peci-cputemp-Add-Skylake-and-Kaby-Lake-client-CPUs.patch \
    file://0002-mtd-spi-nor-Exit-4-byte-mode-on-restore-with-broken-.patch \
    file://0003-hwmon-peci-cputemp-Hide-DTS-margin-on-Skylake-Kaby-L.patch \
    file://0004-hwmon-aspeed-pwm-tacho-Wait-longer-for-slow-fan-tach.patch \
    file://0005-hwmon-aspeed-pwm-tacho-Report-0-RPM-when-no-tach-res.patch \
    "

# The board device tree is not upstream yet; drop it into the kernel tree.
do_patch:append:e3c236d4m4l() {
    install -m 0644 ${UNPACKDIR}/aspeed-bmc-asrock-e3c236d4m4l.dts \
        ${S}/arch/arm/boot/dts/aspeed/
    grep -q aspeed-bmc-asrock-e3c236d4m4l.dtb ${S}/arch/arm/boot/dts/aspeed/Makefile || \
        sed -i 's/^dtb-\$(CONFIG_ARCH_ASPEED) += \\$/&\n\taspeed-bmc-asrock-e3c236d4m4l.dtb \\/' \
            ${S}/arch/arm/boot/dts/aspeed/Makefile
}
