# Step-by-step workflow :

It is recommanded to execute the workflow on the gan4mic environnement from BIOP desktop where all the needed software and environnement are already installed : https://hub.docker.com/r/biop/biop-desktop

## 1. Annotations on QuPath :
- Create a QuPath project
- Charge your images from OMERO
- Make your annotations
- Upload the annotations on OMERO (Extensions > OMERO-RAW > send to OMERO)


## 2. Save images locally from OMERO 
- use the script : [pix2pix_dataset_from_OMERO](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/pix2pix/pix2pix_dataset_from_omero.groovy?ref_type=heads)

All your images are in a folder image-to-sort

## 3. Organize datasets 
- use the script [Sort_images_for_pix2pix&cellpose](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/Cellpose_project/Sort_images_for_cellpose&pix2pix.groovy?ref_type=heads)
- +TEST
- Generate fake annotation's mask as much as you want GAN generated images in your final dataset with [kartoffel_generator](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/pix2pix/kartoffel_generator.ijm?ref_type=heads)


## 4. Run pix2pix
- Open the Pix2pix env : 
``` bash
source activate pix2pix
cd /local/repo_gan/pytorch-CycleGAN-and-pix2pix/
```

Training
``` python
python train.py --dataroot /home/biop/local/repo_GAN/gan-for-annotations/datasets/2.sub_datasets/pix2pix/training --name pix2pix_model_finetuned --model pix2pix --direction BtoA
```
The fine tuned model will be stored in ./checkpoints/

Generating
``` python
python test.py --dataroot /home/biop/local/repo_GAN/gan-for-annotations/datasets/2.sub_datasets/pix2pix/generating --name pix2pix_model_finetuned  --model pix2pix --direction BtoA
```

## 5. Complete datasets with GAN generated images 
- Use the script [rename_pix2pix_images_and_save](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/Cellpose_project/rename_pix2pix_images_and_save.ijm?ref_type=heads)

## 6. Run Cellpose
- open cellpose env : 
```bash 
source activate cellpose
cd /local/repo_gan/cellpose/
```
Training 
```python
cellpose --train --dir /home/biop/sub_dataset/group-9/ --pretrained_model cyto3 --chan 0 --chan2 0 --mask_filter _masks --img_filter _16bit --model_name_out cellpose_model_finetune --no_npy --use_gpu --verbose
```
Prediction
```python
cellpose --dir /home/biop/sub_dataset/test/ --pretrained_model /home/biop/sub_dataset/models/cellpose_model_finetune --chan 0 --chan2 0 --use_gpu --savedir /home/biop/sub_datasaet/result_group_81/ --save_tif --no_npy --verbose
```

## 7. Comparison
- use the script [automatize_MiC](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/Cellpose_project/automatize_MiC.ijm?ref_type=heads)
- On FIJI save the table named ... 
- Analyse your data with the Jupyter notebook [data_analysis](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/data_analysis.ipynb?ref_type=heads)



