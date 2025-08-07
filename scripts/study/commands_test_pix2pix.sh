#!/bin/bash

cd pytorch-CycleGAN-and-pix2pix

source activate pix2pix

echo $CONDA_DEFAULT_ENV

sleep 3

echo "Starting group-9:"
python test.py --dataroot /home/biop/PATH/TO/2.sub_datasets/pix2pix/group-9/ --name pix2pix_group-9 --model pix2pix --direction BtoA --results_dir /home/biop/PATH/TO/2.sub_datasets/cellpose/ --preprocess crop --crop_size 256 --load_size 256 --num_test 90

echo "Starting group-18:"
python test.py --dataroot /home/biop/PATH/TO/2.sub_datasets/pix2pix/group-18/ --name pix2pix_group-18 --model pix2pix --direction BtoA --results_dir /home/biop/PATH/TO/2.sub_datasets/cellpose/ --preprocess crop --crop_size 256 --load_size 256 --num_test 90

echo "Starting group-27:"
python test.py --dataroot /home/biop/PATH/TO/2.sub_datasets/pix2pix/group-27/ --name pix2pix_group-27 --model pix2pix --direction BtoA --results_dir /home/biop/PATH/TO/2.sub_datasets/cellpose/ --preprocess crop --crop_size 256 --load_size 256 --num_test 90

echo "Starting group-36:"
python test.py --dataroot /home/biop/PATH/TO/2.sub_datasets/pix2pix/group-36/ --name pix2pix_group-36 --model pix2pix --direction BtoA --results_dir /home/biop/PATH/TO/2.sub_datasets/cellpose/ --preprocess crop --crop_size 256 --load_size 256 --num_test 90

echo "Starting group-45:"
python test.py --dataroot /home/biop/PATH/TO/2.sub_datasets/pix2pix/group-45/ --name pix2pix_group-45 --model pix2pix --direction BtoA --results_dir /home/biop/PATH/TO/2.sub_datasets/cellpose/ --preprocess crop --crop_size 256 --load_size 256 --num_test 90

echo "Starting group-54:"
python test.py --dataroot /home/biop/PATH/TO/2.sub_datasets/pix2pix/group-54/ --name pix2pix_group-54 --model pix2pix --direction BtoA --results_dir /home/biop/PATH/TO/2.sub_datasets/cellpose/ --preprocess crop --crop_size 256 --load_size 256 --num_test 90

echo "Starting group-63:"
python test.py --dataroot /home/biop/PATH/TO/2.sub_datasets/pix2pix/group-63/ --name pix2pix_group-63 --model pix2pix --direction BtoA --results_dir /home/biop/PATH/TO/2.sub_datasets/cellpose/ --preprocess crop --crop_size 256 --load_size 256 --num_test 90

echo "Starting group-72:"
python test.py --dataroot /home/biop/PATH/TO/2.sub_datasets/pix2pix/group-72/ --name pix2pix_group-72 --model pix2pix --direction BtoA --results_dir /home/biop/PATH/TO/2.sub_datasets/cellpose/ --preprocess crop --crop_size 256 --load_size 256 --num_test 90

echo "Starting group-81:"
python test.py --dataroot /home/biop/PATH/TO/2.sub_datasets/pix2pix/group-81/ --name pix2pix_group-81 --model pix2pix --direction BtoA --results_dir /home/biop/PATH/TO/2.sub_datasets/cellpose/ --preprocess crop --crop_size 256 --load_size 256 --num_test 90

source deactivate pix2pix
