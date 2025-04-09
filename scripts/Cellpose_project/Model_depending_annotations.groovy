import qupath.ext.biop.cellpose.Cellpose2D

clearAllObjects()
createFullImageAnnotation(true)

def entry = QP.getProjectEntry()
def model_path= "cyto2"
def input_channel = "High Contrast DPC"

if (entry.getMetadataValue("model")=="High contrast DPC"){
    model_path = "/home/biop/local/training/Cellpose project/2_Generate_models/models/High_contrast_DPC/cellpose_residual_on_style_on_concatenation_off_train_2025_03_12_08_52_48.703649"
} else if (entry.getMetadataValue("model")=="Brightfield"){
    model_path = "/home/biop/local/training/Cellpose project/2_Generate_models/models/Brightfield/cellpose_residual_on_style_on_concatenation_off_train_2025_03_12_08_58_53.671824"
    input_channel = 'Brightfield'
} else if (entry.getMetadataValue("model")=="mCherry-H2B"){
    model_path = "/home/biop/local/training/Cellpose project/2_Generate_models/models/mCherry_H2B/cellpose_residual_on_style_on_concatenation_off_train_2025_03_12_09_04_45.556248"
    input_channel = 'mCherry-H2B'
} else if (entry.getMetadataValue("model")=="nuclei"){
     model_path = "nuclei"
     if (entry.getMetadataValue("channel")=="High_contrast_DPC"){
         input_channel = "High contrast DPC"
     } else if (entry.getMetadataValue("channel")=="Brightfield") {
         input_channel = "Brightfield"
     } else if (entry.getMetadataValue("channel")=="mCherry-H2B") {
         input_channel = "mCherry-H2B"
}
}
    
//run model

cellpose = Cellpose2D.builder( model_path )
        .pixelSize( 0.3 )
        .channels( input_channel )
        .createAnnotations()
        .build()
        
// Run detection for the selected objects
def imageData = getCurrentImageData()
def pathObjects = getSelectedObjects() // To process only selected annotations, useful while testing
        
// def pathObjects = getAnnotationObjects() // To process all annotations. For working in batch mode
if (pathObjects.isEmpty()) {
    Dialogs.showErrorMessage("Cellpose", "Please select a parent object!")
    return
    }
        
cellpose.detectObjects(imageData, pathObjects)
println 'Cellpose detection script done'
                
