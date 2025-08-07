This workflow used to be addressed to a user aiming to ease their annotation effort in the segmentation of the biology images. It is the same workflow architecture of "study"'s workflow with some differencies : 

- There is no script 2 to generate sub-datasets
- The first script was supposed to generate kartoffel's masks just after creating dataset
- There is still the choice between classical augmentation or GAN augmentation but in one script where the user can choose which kind of augmentation they want. (not implemented yet).

Since this part of my project was not finished, some questions are always not answered : 

- If we train a cellpose model on one train image dowscaled and croped. Will the model work as well on the rest of test images, not dowscaled and not croped ? 

![alt text](https://gitlab.epfl.ch/biop/pauline.mermillod_ptbiop/gan-for-annotations/-/raw/main/ressources/User.lennyFace.png?inline=false)
