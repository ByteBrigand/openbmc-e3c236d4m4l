# create_usbhid.sh only knows the AST2500 and later; the AST2400 virtual hub
# has the same device name and number of ports.
do_install:append:e3c236d4m4l() {
    sed -i 's/^\( *\)\*aspeed,ast2500\*)/\1*aspeed,ast2400*|*aspeed,ast2500*)/' \
        ${D}${bindir}/create_usbhid.sh
    grep -q 'aspeed,ast2400' ${D}${bindir}/create_usbhid.sh || \
        bbfatal "create_usbhid.sh: AST2400 match not added"
}
