# OpenBMC for the ASRock Rack E3C236D4M-4L

An unofficial [OpenBMC](https://github.com/openbmc/openbmc) port for the ASRock
Rack E3C236D4M-4L (ASPEED AST2400 BMC, 32 MB flash). It replaces the stock AMI
MegaRAC firmware.

Not affiliated with or supported by ASRock Rack. **It has been tested on one
board.** A failed flash can leave the BMC dead until you rewrite its flash chip
with an external programmer. Have one ready, and use this at your own risk.

## Status

| Feature | State |
|---|---|
| Host power on, off and reset | works |
| Remote KVM (screen capture over VNC, USB keyboard and mouse) | capture tested; mouse and keyboard are detected by the host |
| Voltages, fans, board and CPU temperatures | works; fan speeds are unreliable below about 40% PWM |
| Fan control | works, tuned for one machine: see [Fans](#fans) |
| Redfish and HTTPS, IPMI over LAN, in-band IPMI (KCS) | works |
| POST codes | works |
| BMC access to the host BIOS flash (`host-spi`) | works, host must be off |
| Let's Encrypt certificate renewal on the BMC | works, optional |
| Network over the shared host port (NC-SI) | works |
| Dedicated BMC network port | enabled, not tested |
| Serial console / Serial over LAN | not working yet |
| Web interface, virtual media | left out, to save flash space |

CPU temperature needed a kernel patch for Skylake and Kaby Lake client CPUs. It
was tested with a Xeon E3-1270 v6.

## Before you start

- **Back up the BMC flash**, and check the backup by reading it twice. You need
  it to go back to the stock firmware. Backups contain your board's own data and
  copyrighted firmware, so don't publish them.
- Get a **3.3 V SPI programmer** (such as a CH341A) and a clip for recovery. The
  BMC chip is the 32 MB one. The 16 MB chip next to it holds the host BIOS.
- Write down the BMC's two **MAC addresses**.
- The image has OpenBMC's **well-known default login**: `root` / `0penBmc`, over
  SSH and HTTPS. Change it at first boot, and never expose the BMC to the
  internet.

## Build

You need a Linux machine that can build
[OpenBMC](https://github.com/openbmc/openbmc#1-prerequisite), with plenty of
free disk space.

```sh
git clone https://github.com/ByteBrigand/openbmc-e3c236d4m4l.git
git clone https://github.com/openbmc/openbmc.git
cd openbmc
git checkout f8001a8818a141c10429724c0cdc5f4a19b68fa5
cp -r ../openbmc-e3c236d4m4l/meta-e3c236d4m4l meta-asrock/
. setup e3c236d4m4l
bitbake obmc-phosphor-image
```

That is the OpenBMC commit this port was developed on. Others may need changes.

The results are in `tmp/deploy/images/e3c236d4m4l/`:

- `image-bmc`: the full 32 MB flash, for the first installation
- `image-kernel` and `image-rofs`: for later updates

If BitBake reports `basehash value changed` for `obmc-phosphor-initramfs` and
exits with an error, look at the task summary. If it says that all tasks
succeeded, the image was built.

## Install over the stock firmware

**With a programmer:** cut AC power, write `image-bmc` to the 32 MB BMC chip,
verify it, and restore power.

**From a root shell on the stock firmware:** this worked on the test board, but
there's no way back without a programmer if it fails. Copy `image-bmc` to the
BMC's RAM and check its checksum. Remount anything on the flash read-only. Then:

```sh
flash_erase /dev/mtd0 0 512
dd if=image-bmc of=/dev/mtd0 bs=64k
```

Check on your system that `mtd0` is the whole 32 MB chip. Read it back and
compare before you reboot. Then **cut AC power**: a plain reboot out of the stock
firmware didn't start OpenBMC.

## First boot

1. The BMC asks for an address by DHCP on the shared host port. The first boot
   takes a few minutes.
2. Log in with `ssh root@<address>` and run `passwd`.
3. Set your MAC addresses. Without this the BMC gets a random one at every boot:

   ```sh
   fw_setenv ethaddr  aa:bb:cc:dd:ee:f0   # shared port
   fw_setenv eth1addr aa:bb:cc:dd:ee:f1   # dedicated port
   reboot
   ```

## Remote KVM

```sh
ssh -L 5900:127.0.0.1:5900 root@<address>
```

Leave that running and connect a VNC viewer that supports Tight encoding with
JPEG, such as TigerVNC, to `127.0.0.1:5900`. The first picture can take about
ten seconds.

The BMC can only capture its **own onboard VGA**. With a graphics card fitted,
set *Advanced > Chipset Configuration > Primary Graphics Adapter* to *Onboard* in
the BIOS. The default is *PCI Express*, which leaves both VGA and the KVM blank,
and loading the BIOS defaults brings it back.

This port allows SSH port forwarding (`ssh -L`) for the KVM. OpenBMC normally
disables it.

## Fans

The fan curves in
`recipes-phosphor/configuration/entity-manager/e3c236d4m4l.json` are for a
machine with fans on `CPU_FAN1`, `REAR_FAN1`, `FRNT_FAN2` and `FRNT_FAN3`, where
the last one ignores PWM. **Adjust the file to your fans and check temperatures
under load.** Headers that aren't listed should run at full speed. If a
configured fan is missing, expect all fans in its zone to run at full speed.

## Update

Copy `image-kernel` and `image-rofs` to `/run/initramfs/` on the BMC under
temporary names, compare their checksums, rename them and run `reboot`. The BMC
is back after about five minutes. **Don't cut power while it is flashing.** Your
settings are kept, and the host keeps running.

## Optional settings

Put these in `conf/local.conf`:

```sh
# Name on the BMC's start page, and the names it is reached at
SSH_IDENTITY_TITLE = "my-bmc"
SSH_IDENTITY_HOSTS = "my-bmc.example.com,192.0.2.10"

# Let's Encrypt certificate through a DNS challenge
ACME_BMC_DOMAIN = "my-bmc.example.com"
ACME_BMC_EMAIL = "you@example.com"
ACME_BMC_DNS_API = "dns_infomaniak"
ACME_BMC_TOKEN_VAR = "INFOMANIAK_API_TOKEN"
```

Store the DNS API token on the BMC in `/var/lib/acme/dns-token` with mode 600.
It isn't part of the image. DNS providers that need more than one secret aren't
supported. Only Infomaniak has been tested.

## Don't disable the Intel ME

On this board, setting the ME's HAP bit seems to work until the board next loses
AC power. After that, **the host no longer boots**. See
[the hardware notes](docs/hardware.md#intel-me).

## Licence

The recipes, scripts and documentation are under the Apache License 2.0, see
[LICENSE](LICENSE). Exceptions:

- The device tree is GPL-2.0-or-later, and the kernel patches are GPL-2.0-only.
- Other patches are under the licence of the project they change.
