# Boot phyboard-pollux board with image built by Isar

## Prepare the image

### Obtain the correct version of kas

```
git clone --branch 4.8.1 https://github.com/siemens/kas.git
```

### Clone repos checkout to the current development branch, adjust git repo url

Clone repos `phybian` and checkout to the current development branch.
The current development branch is "amikan/20260423-0101-ubuntu-noble".

```
git clone --branch amikan/20260423-0101-ubuntu-noble git@github.com:ilbers/phybian.git
```

### Start the kas shell to build Noble image

The command will start the kas shell and build the image
```
./kas/kas-container build ./phybian/phytec_pollux_noble.yml
```

The built image is:
"./build/tmp/deploy/images/phyboard-pollux-imx8mp-3/phytec-qt5demo-image-phybian-vendor-xwayland-noble-phyboard-pollux-imx8mp-3.wic"

Then exit from kas shell:
```
exit
```

It could happen that the last task "do_image_tar" takes too long to finish:
```
Currently  1 running tasks (252 of 255)  98% |#########################################################################################################  |
0: mc:phyboard-pollux-imx8mp-3:phytec-qt5demo-image-1.0-r0 do_image_tar - 21m6s (pid 253066)
```
The task to build wic image (do_image_wic) could be completed already, and we don't need to wait for this "do_image_tar" task to finished. In this case, we can first verify that the wic image has been fully built. Start another terminal from the same directory where the pervious terminal was started, and do the following:
```
ls -lha ./build/tmp/deploy/images/phyboard-pollux-imx8mp-3/phytec-qt5demo-image-phybian-vendor-xwayland-noble-phyboard-pollux-imx8mp-3.wic
```
When the timestamp there shows the wic file has not been modified at least for a couple of minutes, we can safely continue to burn the image to TF card, regardless of whether "do_image_tar" is finished.

### Build Focal image

Before building another image, make sure to clean the build directory:
```
sudo rm -rf build
```

The following command will start the kas shell and build Focal image
```
./kas/kas-container build ./phybian/phytec_pollux_focal.yml
```

The built image is:
"./build/tmp/deploy/images/phyboard-pollux-imx8mp-3/phytec-qt5demo-image-phybian-vendor-xwayland-focal-phyboard-pollux-imx8mp-3.wic"

Then exit from kas shell:
```
exit
```

## Burn the image to TF card:

### Identify TF card device

Insert the TF card and connect the TF card reader to your computer.
Identify which device is your TF card by command:
```
lsblk
```

An example outout would be:
```
NAME                  MAJ:MIN RM   SIZE RO TYPE  MOUNTPOINTS
sda                     8:0    1     0B  0 disk  
sdb                     8:16   1     0B  0 disk  
sdc                     8:32   1     0B  0 disk  
sdd                     8:48   1   7,6G  0 disk  
├─sdd1                  8:49   1  51,1M  0 part  /media/ilbers/boot
└─sdd2                  8:50   1   7,5G  0 part  /media/ilbers/root
nvme0n1               252:0    0 1924,6G  0 disk  

```

The TF card can be identified by the size, which is around 8G. The TF card in
this case is "sdd".

### Burn the prepared image to TF card

Replace "sdx" in "of=/dev/sdx" to your TF card. In this case, it should be "of=/dev/sdd"
```
sudo dd if=./build/tmp/deploy/images/phyboard-pollux-imx8mp-3/phytec-qt5demo-image-phybian-vendor-xwayland-noble-phyboard-pollux-imx8mp-3.wic of=/dev/sdx bs=4M status=progress conv=fsync

sync
```

## Start the board

### Prepare the board
Remove the TF card from card reader and plug it into the board.

Make sure the Boot Mode DIP Switch (S3) is setup to boot from TF(SD) card, according to the Quickstart Guide [[https://download.phytec.de/Products/phyBOARD-Pollux-iMX8M_Plus/Quickstart/phyCORE-i.MX%208M%20Plus%20L-1025e_A5_web.pdf]]. The white switch should be UP for 1 and DOWN for 2, 3 and 4.

Connect the board "X1 USB Debug" port with computer using a USB cable.

Power the board according to the Quickstart Guide.


### Set up serial connection

Identify the UART port by the following command:
```
sudo dmesg | grep tty
```

At the end of the output, it should look like:
```
[357691.929073] usb 1-1: cp210x converter now attached to ttyUSB0
[357691.944398] usb 1-1: cp210x converter now attached to ttyUSB1
```

Then we know the debug port is ttyUSB0.

Set up the serial connection by picocom:
```
sudo picocom -b 115200 /dev/ttyUSB0
```

Press the "ON/OFF" button (S2) or the "Reset" button (S1) on the board.

The board should start to boot and show up some logs via serial. At the end,
it would prompt to login:
```
Ubuntu 24.04.3 LTS phyboard-pollux-imx8mp-3 ttymxc0

phyboard-pollux-imx8mp-3 login:
```

Use username 'root' and password 'root' to login.
