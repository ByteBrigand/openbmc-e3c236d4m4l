# boost.context's ARM assembly is not position independent on armv5e
# (AST2400), which trips the textrel QA check.  Text relocations still work
# with the dynamic loader on ARM; they only cost page sharing.
INSANE_SKIP:${PN}-context:append:e3c236d4m4l = " textrel"
