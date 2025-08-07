This workflow aim to ease your annotation effort in the segmentation of the images of your dataset. Instead of annotating several images to train/fine tune your segmentation model, you will need to annotate only one. 
- Your images need to be at least 768x768 pixels.
- It is recommanded to execute the workflow on the gan4mic environnement from BIOP desktop where all the needed softwares and environments are already installed : https://hub.docker.com/r/biop/biop-desktop

# Step-by-step workflow :

## 0. Annotations on QuPath :
- Create a QuPath project
- Load your images from OMERO
- Make your annotations
- Upload the annotations on OMERO (Extensions > OMERO-RAW > send to OMERO)


## 1. Save images locally from OMERO 
- use the script : [pix2pix_dataset_from_OMERO](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/pix2pix/pix2pix_dataset_from_omero.groovy?ref_type=heads)


This script will : 
- connect to your dataset on OMERO
- open images from the dataset one by one 

/!\ You need to have annotated each images with a full image annotation named with path class :"Training" or " Test"
- for Training images :
	- resize and downscale if needed 
	- change the caracteristics (RGB, 8bits, 16bits, 32bits)
	- crop in 9 crops while exclude empty crops. Will return a list of valid crops from 0 to 8.
	- generate corresponding label images and masks for the differents trainings.
	- save them all in folders
- for Test images :
	- resize and downscale if needed
	- save them all in folders
		
/!\ Don't forget to change : 
- the crop_size variable line 136 --> must be 256, 512, 1024 to be compatible with pix2pix
- the parameters of kartoffelGenerator() at line 214 :
    - **n_image** : 		change the number of "fake mask" you want. It depends of the wanted ratio real/fake images in your dataset. See readme.md to more infos
    - **image_size** : 		size of the image, must be the same as your training set (crop_size)
    - **nuke_size** :		size of nuclei 
    - **nuke_delta** : 		rotation and shape of nuclei
    - **density_array** : 	set your wanted densities. It can contain as much step as you want (below n_image). Tips : stay in range 10 ~ 50
 

## 3. Run pix2pix
- Open the Pix2pix env : 
``` bash
source activate pix2pix
cd /local/repo_gan/pytorch-CycleGAN-and-pix2pix/
```

Training
``` python
python train.py --dataroot /home/biop/local/repo_GAN/pytorch-CycleGAN-and-pix2pix/datasets/datasets/pix2pix/ --name pix2pix_model_finetuned_03.07.2025 --model pix2pix --direction BtoA
```

Pix2pix will recognize folders "train" and "test" so no need to precize "/train" at the end of the path:

The fine tuned model will be stored in ./checkpoints/

Generating
``` python
python test.py --dataroot /your/path/to/datasets/pix2pix --name pix2pix_model_finetuned  --model pix2pix --direction BtoA --results_dir /your/path/to/datasets/cellpose
```

## 5. Complete datasets with GAN generated images 
- Use the script [rename_pix2pix_images_and_save](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/Cellpose_project/rename_pix2pix_images_and_save.ijm?ref_type=heads)

This script will help you to organize your dataset after having generate the artificial part of your dataset with pix2pix:
Pix2pix will save your "generated data" in a folder ./pix2pix_model_finetuned/test_latest/images where you told it to save, by default "/your/path/to/datasets/cellpose"

This folder will contain 3 images : 
- id_real_A	--> the masks generated with kartoffelGenerator
- id_real_B	--> the empty black image to help pix2pix
- id_fake_B	--> the artificial image generated from the mask

This script will move id_real_A and id_fake_B into "/your/path/to/datasets/cellpose/train" and will transform the mask image in a label image, mandatory for Cellpose training.

## 6. Run Cellpose
- open cellpose env : 
```bash 
source activate cellpose
cd /local/repo_gan/cellpose/
```
Training 
```python
cellpose --train --dir /your/path/to/datasets/cellpose/train --pretrained_model cyto3 --chan 0 --chan2 0 --mask_filter _masks  --model_name_out cellpose_model_finetune --no_npy --use_gpu --verbose
```
Prediction
```python
cellpose --dir /your/path/to/datasets/cellpose/test --pretrained_model /your/path/to/datasets/cellpose/train/models/cellpose_model_finetune --chan 0 --chan2 0 --use_gpu --savedir /your/path/to/datasets/cellpose/test --save_tif --no_npy --verbose
```
/!\ Do not forget to change paths !
## 7. Comparison
- use the script [automatize_MiC](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/Cellpose_project/automatize_MiC.ijm?ref_type=heads)
- On FIJI save the table named ... 
- Analyse your data with the Jupyter notebook [data_analysis](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/data_analysis.ipynb?ref_type=heads)



