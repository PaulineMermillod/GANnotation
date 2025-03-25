#@File(style="directory" , value="/home/biop/local/training/Cellpose project/") dir
print(dir);

fileList = getFileList(dir);
Array.print(fileList);

separator = "_";


for (n = 0; n < lengthOf( fileList ) ; n++) {
	print("itteration N.",n);
	name1 = fileList[n];
	print("name1 = ",name1);
	split1 = split(name1, separator);
	if (split1[3] == "sam") {
		for (m = 0; m < lengthOf( fileList ) ; m++) {
			name2 = fileList[m];
			print("name2 = ",name2);
			split2 = split(name2, separator);
			if (split2[3] == "stardist") {
			
				
				truthMaskPath = "/home/biop/local/training/Cellpose project/1_annotation_saga/annotation_saga_mask/"+name1;
			    testMaskPath = "/home/biop/local/training/Cellpose project/1_annotation_saga/annotation_saga_mask/"+name2;
				print("truth Mask = ",name1);	
				print("test Mask = ",name2);	
			
				run("Mask instant Comparator",
			            "truth_mask_path=["+truthMaskPath+"] " +
			            "test_mask_path=["+testMaskPath+"] " +
			            "show_images truth_roi_zip_path=[] test_roi_zip_path=[] pixel object_(iou=0.5) object_(varying_iou) minimum_iou_threshold=0.50 maximum_iou_threshold=1 increment_of_iou_threshold=0.05 minimum_size_for_objects=0 minimum_distance_to_border=0");
			    
			    print("Mic done ===========================================");
			
				selectImage(name1);
				close();
				selectImage(name2);
				close();	
		}
		}
	}
}

/*
 * permet d'ouvrir un menu déroulant pour sélectionner quel type de données on a
 * #@String(choices={"GT vs 1 modality","GT vs models"}) analysis_type

print(analysis_type)

if ( analysis_type == "GT vs models"){
	blallblb
	
}else{
	blobloblb
}
 */
		
		
	