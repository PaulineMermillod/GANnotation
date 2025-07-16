The "study" workflow allow you to create different datasets with different among of real and fake crops to studying the best ratio. This is the main difference between this workflow and the "user" workflow. 

# Step-by-step workflow

## 1. Annotations on QuPath :
- Create a QuPath project
- Charge your images from OMERO
- Make your annotations
- Upload the annotations on OMERO (Extensions > OMERO-RAW > send to OMERO)


## 2. Save images locally from OMERO 
- use the script : [pix2pix_dataset_from_OMERO](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/study/pix2pix_dataset_from_omero.groovy)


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
    - n_image : 		change the number of "fake mask" you want. It depends of the wanted ratio real/fake images in your dataset. See readme.md to more infos
    - image_size : 		size of the image, must be the same as your training set (crop_size)
    - nuke_size :		size of nuclei 
    - nuke_delta : 		rotation and shape of nuclei
    - density_array : 	set your wanted densities. It can contain as much step as you want (below n_image). Tips : stay in range 10 ~ 50
 
- faire la même chose avec les images test
- s'assurer que les images test cellpose sont dans le groupe avec le dossier images train

## 3 Augmented dataset

### 3.1 Classical augmentation

### 3.2 GAN augmentation 

 commande pix2pix : 

 train :
 ``` python 
 python train.py --dataroot /home/biop/2.sub_datasets_512/pix2pix/group-54/ --name pix2pix_group54 --model pix2pix --dataset_mode aligned --direction BtoA --preprocess scale_width --crop_size 512 --load_size 512
```
test : 
``` python 
python test.py --dataroot /home/biop/2.sub_datasets_512/pix2pix/group-81/ --name pix2pix_group81 --model pix2pix --direction BtoA --results_dir /home/biop/2.sub_datasets_512/cellpose --preprocess scale_width --crop_size 512 --load_size 512 --num_test 90
```
* --result_dir doit être dans le dossier /dataset/cellpose/
* --load_size permet d'avoir un output en 512 pixels
* --num_test doit être supérieur ou égale au nombre d'images test sinon le test s'arrêtera et ne fera pas toutes les images

- utiliser le script sort_pix2pix_generated_images pour copier les images de pis2pis dans les dossiers train de cellpose

commandes cellpose : 

train :
``` python
cellpose --train --dir /home/biop/cellpose_dataset/cellpose/group-72/ --pretrained_model cyto3 --chan 0 --chan2 0 --mask_filter _masks --model_name_out cellpose_finetune_group-72 --no_npy --use_gpu --verbose
```
You can use the script : [commands_training.sh](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/study/commands_training.sh?ref_type=heads) to execute all the commands at once.

Do not forget to give the permissions before run the script : 
``` bash
chmod +x commands_training.sh
```

test : 
``` python
cellpose --dir /home/biop/cellpose_dataset/cellpose/group-81_test_512/ --pretrained_model /home/biop/cellpose_dataset/cellpose/group-81/models/cellpose_finetune_group-81 --chan 0 --chan2 0 --use_gpu --savedir /home/biop/cellpose_dataset/cellpose/masks_to_compare/ --save_tif --no_npy --verbose
```
You can use the script : [commands_test.sh](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/study/commands_test.sh?ref_type=heads) to execute all the commands at once.

Do not forget to give the permissions before run the script : 
``` bash
chmod +x commands_test.sh
```

ne pas oublier de faire une fois cellpose avec le modèle cyto3 sans finetuning. Dans ce cas, remplacer le chemin du modèle par "cyto3" uniquement et changer le nom des images output (à la main pour le moment)

/!\ enregistrer tous les output de chaque model dans "GT_masks" avec les masks GT des images test.

/!\ ne pas oublier de faire les prédictions avec cyto3 pour comparer les performances. La création d'un folder "cyto3" dans le dossier cellpose n'a pas été implanter encore, il faut le faire à la main --> ne pas oublier d'ajouter le tag "_cyto3" dans le nom des images pour faciliter l'analyse des données.