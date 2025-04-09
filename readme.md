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

![visual_comparaison_annotation_methods](resources/visual_comparaison_annotation_methods.png)

* record annotation time and save it in images's metadatas
* upload on OMERO
* use Pivotable to make graph 
[...]

# 3. Compare models

* Fine-tune model "nuclei" from CellPose with the set of SAM annotated images 
* QuPath script to run a model on images regarding their metadata : [Model_depending_annotations](scripts/Model_depending_annotations.groovy)

## 3.1 MIC










### code presentation

```	java
import mypackage
```

### hypertext link

A groovy script to segement nuclei [Model_depending_annotations](scripts\Model_depending_annotations.groovy)

### import image 

This is terminal with biop-desktop running : 

![a terminal screenhoot](resources/running_biop-desktop.png)