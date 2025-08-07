#!/bin/bash

source activate cellpose

echo $CONDA_DEFAULT_ENV

sleep 3

echo "Starting cyto3:"
cellpose --dir /home/biop/PATH/TO/2.sub_datasets/cellpose/cyto3/ --pretrained_model cyto3 --chan 0 --chan2 0 --use_gpu --savedir /home/biop/PATH/TO/2.sub_datasets/cellpose/GT_masks/ --save_tif --no_npy --verbose

echo "Starting group-9:"
cellpose --dir /home/biop/PATH/TO/2.sub_datasets/cellpose/group-9/test/ --pretrained_model /home/biop/PATH/TO/2.sub_datasets/cellpose/group-9/train/models/cellpose_finetune_group-9 --chan 0 --chan2 0 --use_gpu --savedir /home/biop/PATH/TO/2.sub_datasets/cellpose/GT_masks/ --save_tif --no_npy --verbose

echo "Starting group-18:"
cellpose --dir /home/biop/PATH/TO/2.sub_datasets/cellpose/group-18/test/ --pretrained_model /home/biop/PATH/TO/2.sub_datasets/cellpose/group-18/train/models/cellpose_finetune_group-18 --chan 0 --chan2 0 --use_gpu --savedir /home/biop/PATH/TO/2.sub_datasets/cellpose/GT_masks/ --save_tif --no_npy --verbose

echo "Starting group-27:"
cellpose --dir /home/biop/PATH/TO/2.sub_datasets/cellpose/group-27/test/ --pretrained_model /home/biop/PATH/TO/2.sub_datasets/cellpose/group-27/train/models/cellpose_finetune_group-27 --chan 0 --chan2 0 --use_gpu --savedir /home/biop/PATH/TO/2.sub_datasets/cellpose/GT_masks/ --save_tif --no_npy --verbose

echo "Starting group-36:"
cellpose --dir /home/biop/PATH/TO/2.sub_datasets/cellpose/group-36/test/ --pretrained_model /home/biop/PATH/TO/2.sub_datasets/cellpose/group-36/train/models/cellpose_finetune_group-36 --chan 0 --chan2 0 --use_gpu --savedir /home/biop/PATH/TO/2.sub_datasets/cellpose/GT_masks/ --save_tif --no_npy --verbose

echo "Starting group-45:"
cellpose --dir /home/biop/PATH/TO/2.sub_datasets/cellpose/group-45/test/ --pretrained_model /home/biop/PATH/TO/2.sub_datasets/cellpose/group-45/train/models/cellpose_finetune_group-45 --chan 0 --chan2 0 --use_gpu --savedir /home/biop/PATH/TO/2.sub_datasets/cellpose/GT_masks/ --save_tif --no_npy --verbose

echo "Starting group-54:"
cellpose --dir /home/biop/PATH/TO/2.sub_datasets/cellpose/group-54/test/ --pretrained_model /home/biop/PATH/TO/2.sub_datasets/cellpose/group-54/train/models/cellpose_finetune_group-54 --chan 0 --chan2 0 --use_gpu --savedir /home/biop/PATH/TO/2.sub_datasets/cellpose/GT_masks/ --save_tif --no_npy --verbose

echo "Starting group-63:"
cellpose --dir /home/biop/PATH/TO/2.sub_datasets/cellpose/group-63/test/ --pretrained_model /home/biop/PATH/TO/2.sub_datasets/cellpose/group-63/train/models/cellpose_finetune_group-63 --chan 0 --chan2 0 --use_gpu --savedir /home/biop/PATH/TO/2.sub_datasets/cellpose/GT_masks/ --save_tif --no_npy --verbose

echo "Starting group-72:"
cellpose --dir /home/biop/PATH/TO/2.sub_datasets/cellpose/group-72/test/ --pretrained_model /home/biop/PATH/TO/2.sub_datasets/cellpose/group-72/train/models/cellpose_finetune_group-72 --chan 0 --chan2 0 --use_gpu --savedir /home/biop/PATH/TO/2.sub_datasets/cellpose/GT_masks/ --save_tif --no_npy --verbose

echo "Starting group-81:"
cellpose --dir /home/biop/PATH/TO/2.sub_datasets/cellpose/group-81/test/ --pretrained_model /home/biop/PATH/TO/2.sub_datasets/cellpose/group-81/train/models/cellpose_finetune_group-81 --chan 0 --chan2 0 --use_gpu --savedir /home/biop/PATH/TO/2.sub_datasets/cellpose/GT_masks/ --save_tif --no_npy --verbose

source deactivate cellpose