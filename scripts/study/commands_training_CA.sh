#!/bin/bash

source activate cellpose

echo $CONDA_DEFAULT_ENV

sleep 3

echo "Starting group-9:"
cellpose --train --dir /home/biop/local/repo_GAN/gan-for-annotations/datasets/256_groupA/2.sub_datasets_CA/cellpose/group-9/train/ --pretrained_model cyto3 --chan 0 --chan2 0 --mask_filter _masks --model_name_out cellpose_finetune_group-9 --no_npy --use_gpu --verbose

echo "Starting group-18:"
cellpose --train --dir /home/biop/local/repo_GAN/gan-for-annotations/datasets/256_groupA/2.sub_datasets_CA/cellpose/group-18/train/ --pretrained_model cyto3 --chan 0 --chan2 0 --mask_filter _masks --model_name_out cellpose_finetune_group-18 --no_npy --use_gpu --verbose

echo "Starting group-27:"
cellpose --train --dir /home/biop/local/repo_GAN/gan-for-annotations/datasets/256_groupA/2.sub_datasets_CA/cellpose/group-27/train/ --pretrained_model cyto3 --chan 0 --chan2 0 --mask_filter _masks --model_name_out cellpose_finetune_group-27 --no_npy --use_gpu --verbose

echo "Starting group-36:"
cellpose --train --dir /home/biop/local/repo_GAN/gan-for-annotations/datasets/256_groupA/2.sub_datasets_CA/cellpose/group-36/train/ --pretrained_model cyto3 --chan 0 --chan2 0 --mask_filter _masks --model_name_out cellpose_finetune_group-36 --no_npy --use_gpu --verbose

echo "Starting group-45:"
cellpose --train --dir /home/biop/local/repo_GAN/gan-for-annotations/datasets/256_groupA/2.sub_datasets_CA/cellpose/group-45/train/ --pretrained_model cyto3 --chan 0 --chan2 0 --mask_filter _masks --model_name_out cellpose_finetune_group-45 --no_npy --use_gpu --verbose

echo "Starting group-54:"
cellpose --train --dir /home/biop/local/repo_GAN/gan-for-annotations/datasets/256_groupA/2.sub_datasets_CA/cellpose/group-54/train/ --pretrained_model cyto3 --chan 0 --chan2 0 --mask_filter _masks --model_name_out cellpose_finetune_group-54 --no_npy --use_gpu --verbose

echo "Starting group-63:"
cellpose --train --dir /home/biop/local/repo_GAN/gan-for-annotations/datasets/256_groupA/2.sub_datasets_CA/cellpose/group-63/train/ --pretrained_model cyto3 --chan 0 --chan2 0 --mask_filter _masks --model_name_out cellpose_finetune_group-63 --no_npy --use_gpu --verbose

echo "Starting group-72:"
cellpose --train --dir /home/biop/local/repo_GAN/gan-for-annotations/datasets/256_groupA/2.sub_datasets_CA/cellpose/group-72/train/ --pretrained_model cyto3 --chan 0 --chan2 0 --mask_filter _masks --model_name_out cellpose_finetune_group-72 --no_npy --use_gpu --verbose

echo "Starting group-81:"
cellpose --train --dir /home/biop/local/repo_GAN/gan-for-annotations/datasets/256_groupA/2.sub_datasets_CA/cellpose/group-81/train/ --pretrained_model cyto3 --chan 0 --chan2 0 --mask_filter _masks --model_name_out cellpose_finetune_group-81 --no_npy --use_gpu --verbose

source deactivate cellpose
