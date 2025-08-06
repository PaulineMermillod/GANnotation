The "study" workflow allow you to create different datasets with different among of real and fake crops to studying the best ratio. This is the main difference between this workflow and the "user" workflow. 

# Step-by-step workflow

## 1. Annotations on QuPath :
- Create a QuPath project
- Charge your images from OMERO
- Make your annotations
- Upload the annotations on OMERO (Extensions > OMERO-RAW > send to OMERO)


## 2. Save images locally from OMERO 
- Use the script : [1.Dataset_from_OMERO.groovy](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/study/1.Dataset_from_omero.groovy?ref_type=heads)


This script will : 
- Connect to your dataset on OMERO
- Open images from the dataset one by one 

/!\ You need to have annotated each images with a full image annotation named with path class :"Training" or " Test"
- for Training images :
	- Resize and downscale if needed 
	- Change the caracteristics (RGB, 8bits, 16bits, 32bits)
	- Crop in 9 crops while exclude empty crops. Will return a list of valid crops from 0 to 8.
	- generate corresponding label images and masks for the differents trainings.
	- save them all in folders
- for Test images :
	- resize and downscale if needed
	- save them all in the folder "1.images_to_sort" 
		
/!\ Don't forget to change : 
- the crop_size variable line 136 --> must be 256, 512, 1024 to be compatible with pix2pix
- the parameters of kartoffelGenerator() at line 214 :
    - **n_image** : 		change the number of "fake mask" you want. It depends of the wanted ratio real/fake images in your dataset. See readme.md to more infos
    - **image_size** : 		size of the image, must be the same as your training set (crop_size)
    - **nuke_size** :		size of nuclei 
    - **nuke_delta** : 		rotation and shape of nuclei
    - **density_array** : 	set your wanted densities. It can contain as much step as you want (below n_image). Tips : stay in range 10 ~ 50
 
- faire la même chose avec les images test : [2.Sort_images_for_cellpose&pix2pix_TEST_IMAGES.groovy](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/study/2.Sort_images_for_cellpose&pix2pix_TEST_IMAGES.groovy?ref_type=heads)

## 3 Augmented dataset

Once you have created the dataset : "2.sub_datasets" you can augment it with a **classical augmentation** (images flip and rotation) or a **GAN augmentation** (with artificail images). 

### 3.1 Classical augmentation

* use the script : [3.Classical_augmentation.groovy](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/study/3.%20Classical_augmentation.groovy?ref_type=heads)

This script will :
* open every folders created by the previous script ("group-9", "group-18" etc) 
* perform 1 inversion and 3 rotations for each crop (the original and the inverted) and save 7 new crops from 1 crop
* compute the total number of crops in the folder after augmented every crops 
* reduce the dataset size to 90 crops (or a given number) --> crops to be deleted are randomly choosen

TODO : make it generate only the needed number of crops instaed of deleting them after because it is time consuming

### 3.2 GAN augmentation 

To generate artificial crops :
- Open a beash terminal 
- Run the pix2pix env : 
``` bash
source activate pix2pix
cd /local/repo_gan/pytorch-CycleGAN-and-pix2pix/
```

Training :
``` python
python train.py --dataroot ~/2.sub_datasets/pix2pix/ --name pix2pix_group-X --model pix2pix --dataset_mode aligned --direction BtoA --preprocess crop --crop_size 256 --load_size 256
```
* Change --crop_size and --load_size with the size of your input. Especially for 256 crops input, if generated with the [script 1](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/study/1.Dataset_from_omero.groovy?ref_type=heads), it can be 255 and 257 crops.
* Pix2pix will recognize folders "train" and "test" in the pix2pix'main folder so no need to precize "/train" at the end of the path.
* The fine tuned model will be stored in ./checkpoints/

Generating : 
``` python
python test.py --dataroot ~/2.sub_datasets/pix2pix/ --name pix2pix_group-X --model pix2pix --direction BtoA --results_dir ~/2.sub_datasets/cellpose/ --preprocess crop --crop_size 256 --load_size 256 --num_test 90

```

* Change --crop_size and --load_size with the size of your ouput
* Change --num_test depending on the number of test images. Juste make sur that the number is higher than the actual number of test images or it will stop early.

To automatize the running of the x bash commands, I recommend to use the shell files : [commands_training_pix2pix.sh](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/study/commands_training_pix2pix.sh?ref_type=heads) and [commands_test_pix2pix.sh](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/study/commands_test_pix2pix.sh?ref_type=heads). 

Do not forget to give the permissions before run the script : 
``` bash
chmod +x commands_training_pix2pix.sh commands_test_pix2pix.sh
```

After the generating, use the script : [4.sort_pix2pix_generated_images.groovy](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/study/4.sort_pix2pix_generated_images.groovy?ref_type=heads) to sort and rename every artificial crops.

This script will :
- move artificals crops from ~/2.subdatasets/cellpose/pix2pix_group-X/test_latest/images to ~/2.subdatasets/cellpose/group-X/train/
- Turn mask images into label images (using thresholding)
- rename crops according to their function : 
	- X_fake_B.png --> X.tif
	- X_real_A.png --> X_masks.tif

This nomenclature will allow cellpose to differenciate the mask from the original crop. 

Each train folder of each group folder is now composed of 180 crops : 90 real or real-looking crops and 90 masks, ready for the cellpose training.

## 4. Cellpose training and prediction 

You will now perform a cellpose finetuning of cyto3 model with each of datasets countaning different amount of real and artificial crops.

Run the "cellpose" environnement :
``` bash
source activate cellpose
```
### Training

```bash
cellpose --train --dir ~/2.sub_datasets/cellpose/group-X/train/ --pretrained_model cyto3 --chan 0 --chan2 0 --mask_filter _masks --model_name_out cellpose_finetune_group-X --no_npy --use_gpu --verbose
```
The model will be saved in ~/2.sub_datasets/cellpose/group-X/train/models/

### Prediction

```bash
cellpose --dir ~/2.sub_datasets/cellpose/group-X/test/ --pretrained_model ~/2.sub_datasets/cellpose/group-X/train/models/cellpose_finetune_group-X --chan 0 --chan2 0 --use_gpu --savedir ~/2.sub_datasets/cellpose/GT_masks/ --save_tif --no_npy --verbose
```
Choose the savedir to have all the predictions of each model in one directory with the ground truth masks ! All of them will be compared to the GT at the end of the workflow.

/!\ Do not forget to make a prediction with cyto3 non-finetuned.

To automatize the running of the 10 bash commands, I recommend to use the shell files : [commands_training_GAN.sh](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/study/commands_training_GAN.sh?ref_type=heads) and [commands_test_GAN.sh](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/study/commands_test_GAN.sh?ref_type=heads). 

Do not forget to give the permissions before run the script : 
``` bash
chmod +x commands_training_GAN.sh commands_test_GAN.sh
```
All the predictions will be saved in the same folder (GT_Masks) with GT masks to be compared.

## 5. Comparison with Masks instant Comparator

On FIJI, open the script : [automatize_MiC.groovy](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/study/automatize_MiC.groovy?ref_type=heads)

This script will open every predictions in the folder "GT_masks" and compare them with the corresponding GT mask using MiC.

Once the script is done running, save the window named "Masks comparison Object with IoU threshold" as a csv. 

Do the same for every condition : without GAN, classical augmentation and GAN augmentation. At the end you will have 3 csv.

## 6. Data visualization 

Use the jupyter notebook : 

