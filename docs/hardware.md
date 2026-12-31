# Hardware notes

Worked out from the stock firmware (AMI MegaRAC 7.22) and checked on one
E3C236D4M-4L with BIOS P2.40.

## Overview

- BMC: AST2400 (ARM926EJ-S), 256 MB RAM of which 32 MB is video memory, 32 MB SPI
  flash (MX25L25635F)
- Host BIOS: 16 MB SPI flash (W25Q128), which the BMC can take over
- BMC console: UART5 (`ttyS4`). OpenBMC uses 115200 baud, the stock firmware 38400
- `eth0`: NC-SI on the shared host port. `eth1`: dedicated port

## GPIOs

| Pin | Function |
|---|---|
| C0 | case open input |
| C3 | reset out, open drain, 1 s low pulse |
| C4 | power button out, open drain: 1 s to power on, 5 s to force off |
| C5 | ID LED status input |
| C6 | ID LED toggle, low pulse |
| D0 | heartbeat LED, active low |
| D2 | system fault LED, active low |
| D3, H4 | driven low by the stock firmware, purpose unknown |
| G0 | enables the battery voltage reading, active high |
| H5 | power good input, high when the host is on |
| J0 | throttle output |
| J1 | CPU THERMTRIP input, active low |

## Fans

Tach and PWM channels have the same number.

| Channel | Header |
|---|---|
| 0 | CPU_FAN1 |
| 2 | REAR_FAN1 |
| 3 | REAR_FAN2 |
| 4 | FRNT_FAN1 |
| 5 | FRNT_FAN2 |
| 6 | FRNT_FAN3 |

## Voltages

| ADC channel | Rail | ADC channel | Rail |
|---|---|---|---|
| 0 | 5 V standby | 7 | VCCST SFR |
| 1 | 3.3 V standby | 8 | VPPM |
| 2 | VCORE | 9 | 3.3 V |
| 3 | VCCSA | 10 | 5 V |
| 4 | VCCM | 11 | 12 V |
| 5 | V1.0M | 12 | battery, only while G0 is high |
| 6 | VCCIO | | |

## I2C

| Bus | Address | Device |
|---|---|---|
| 1 | 0x2d | NCT6791D hardware monitor, answers only while the host is on |
| 1 | 0x1c, 0x1d | unknown |
| 3 | 0x16 | Intel ME (SPS) |
| 3 | 0x61, 0x64, 0x70 | unknown |
| 4 | 0x70, 0x71 | unknown |

Don't load the `nct6775` driver on the host at the same time.

## Problems and fixes

- **No warm reboot:** U-Boot leaves the flash in 4-byte address mode, which the
  boot ROM can't read. Fixed with `broken-flash-reset` and a kernel patch.
- **Fans stuck at 100% after host power-on:** io_uring loses completions on this
  CPU's virtually tagged cache. `dbus-sensors` is patched not to use it.
- **Slow fans read 0 RPM:** the tach controller times out. Patches make it wait
  longer and report 0 instead of an error, but it stays unreliable below about
  40% PWM.
- **KVM without a picture:** a reserved memory region at a fixed address clashed
  with memory already in use at boot. The kernel now places it.

## Host BIOS flash

With the host off, `host-spi bmc` connects the BIOS chip to the BMC as an MTD
device named `pnor`. Run `host-spi host` before powering the host on. **Back up
the chip first**: read it twice and compare.

## Intel ME

This board runs Intel SPS 4.1.4.54. **Don't set the HAP bit.** The host boots at
first, because the change only takes effect once the ME restarts, after AC power
is lost. From then on:

- The host hangs in POST at "waiting for BMC init", at code 27 or 28. With the ME
  enabled, the first boot after AC loss resets itself at code 28 and carries on.
  With HAP set it never comes back from that reset. The likely reason is that a
  halted ME can't complete it.
- After a forced power-off it can ignore power-on until AC power is cut again.

Clearing the HAP bit in the BIOS flash and cutting AC power fixed it. An image cleaned with
`me_cleaner` passed POST but stopped every time at "ME is running in recovery
mode", waiting for F1.
