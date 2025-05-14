# gan for annotations

Created by: Romain Guiet

Gitlab URL: https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations

Data folder on BIOP server: 

	WIN: \\\sv-nas1.rcp.epfl.ch\ptbiop-raw\public\pauline.mermillod_PTBIOP\gan-for-annotations

	MAC: smb:///sv-nas1.rcp.epfl.ch/ptbiop-raw/public/pauline.mermillod_PTBIOP/gan-for-annotations


# 1. Data curation

* Dataset : HeLa cells #157, acquired on PE-Operetta
* Path : On WilyKat : `\\InSilico_Channels_DL\20210412_Romain_timelapse\TimeLapse2\20210904_TL2__2021-04-09T17_14_09-Measurement 1\Images\`
* Extraction of 150 images with Operetta importer
* Downsample : 1
* Timepoint : 42

## 1.1 Identify FOV

* Rating images quality regarding focus, if all cells have nucleus, cells density and presence of artefact in Google sheet [Image_sorting](https://docs.google.com/spreadsheets/d/1WyxrPhfq_hkkOqtwYbQZK4TP5YXt9TMBiG5rsVzN4oo/edit?gid=0#gid=0)
* Selection of the 10 best images to train models

## 1.2 Upload on OMERO

* Upload with omero insight
* OMERO project [annotations_saga](https://omero.epfl.ch/webclient/?show=project-3858)
* Duplication of the images with util_script->Duplicate Images

# 2. Make annotations

* On Cellpose, with different methods :
	- by hand (Cellpose wand tool)
	- with SAM (Meta's Segment anything model)
	- with StarDist

* QuPath script to only annotate image with metadata "StarDist" : [Labeling_for_stardist_annotations.groovy](scripts/Labeling_for_stardist_annotations.groovy) 

Visual comparaison of annotations quality : 

![visual_comparaison_annotation_methods](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/raw/main/ressources/visual_comparaison_annotation_methods.png)

* record annotation time and save it in images's metadatas
* upload on OMERO
* use Pivotable to make graph 
[...]

# 3. Compare models

* Fine-tune model "nuclei" from CellPose with the set of SAM annotated images 
* QuPath script to run a model on images regarding their metadata : [Model_depending_annotations](scripts/Model_depending_annotations.groovy)

## 3.1 MIC


# 4. Generate artificials images with Pix2pix

## 4.1 clone repository

* clone the [CycleGAN and pix2pix](https://github.com/junyanz/pytorch-CycleGAN-and-pix2pix) Github repository which is the Pytorch version of [Pix2pix](https://github.com/phillipi/pix2pix) and is under active development

## 4.2 train & test pix2pix with façades dataset

Tuto on [Github](https://github.com/junyanz/pytorch-CycleGAN-and-pix2pix)

* Download facades pix2pix dataset :
``` python
bash ./datasets/download_pix2pix_dataset.sh facades
```

* Train the model:
``` python
python train.py --dataroot ./datasets/facades --name facades_pix2pix --model pix2pix --direction BtoA
```

* Test the model :
```python
python test.py --dataroot ./datasets/facades --name facades_pix2pix --model pix2pix --direction BtoA
```
The model will be save here : ./checkpoints/facades_pix2pix
The test results will be saved to a html file here: ./results/facades_pix2pix/test_latest/index.html. 

## 4.3 Build the dataset to run our own pix2pix model

The groovy script [pix2pix_dataset_from_omero.groovy](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/pix2pix/pix2pix_dataset_from_omero.groovy?ref_type=heads) create two datasets : one to train a pix2pix model (the same way than facades dataset), the other to train the corresponding Cellpose model.

This script : 
1) Ask OMERO for images and objects without downloading them
2) Select wanted channel
3) Set B&C to avoid clipping (=loss of information when changing image type)
4) Change image type from 16 bits to RGB (only for pix2pix)
5) Export mask image thanks to Rois2Labels plugin
6) Split image and mask in 9 squares (2160/3 = 720)
7) Combine them
8) Save them

/!\ to run locally, pix2pix require images in 256x256 pixels

Example of dataset you need tp have at the end : 


![alt text](image-4.png)

## 4.4 Generate artificial images with pix2pix model

First, we need to generate artificial masks with [kartoffel_generator.imj](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/blob/main/scripts/pix2pix/kartoffel_generator.ijm?ref_type=heads), then the pix2pix model will generate artificial microscopy images from the masks.

![alt text](image-2.png)












### code presentation

```	java
import mypackage
```

### hypertext link

A groovy script to segement nuclei [Model_depending_annotations](scripts\Model_depending_annotations.groovy)

### import image 

This is terminal with biop-desktop running : 

![a terminal screenhoot](resources/running_biop-desktop.png)