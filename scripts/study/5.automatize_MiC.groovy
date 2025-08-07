def dc = new DirectoryChooser("Select GT directory")
def dirPath = dc.getDirectory()
def dir = new File(dirPath)

// 1. Parcourir tous les fichiers
def files = dir.listFiles().findAll { it.isFile() && it.name.endsWith(".tif") }

// 2. Séparer en gtList et testList
def gtList = files.findAll { it.name.contains("GT") }
def testList = files.findAll { it.name.contains("cp") }

println "Found ${gtList.size()} ground truth images."
println "Found ${testList.size()} test images."

// 3. Boucle sur gtList
for (gtFile in gtList) { 
	def gtSplit = gtFile.name.split("_")
    def gtID = gtSplit[0]

    // 4. Boucle sur testList
    for (testFile in testList) {
        def testSplit = testFile.name.split("_")
        def testID = testSplit[0]

        // 5. Comparer ID
        if (gtID == testID) {
            println "Comparing ID: ${gtID} -> GT: ${gtFile.name} vs Test: ${testFile.name}"

            // Ouvrir les deux images
            IJ.open(testFile.getAbsolutePath())
            IJ.open(gtFile.getAbsolutePath())

            // Lancer Mask instant Comparator
            IJ.run("Mask instant Comparator",
                   "truth_mask_path=[" + gtFile.getAbsolutePath() + "] " +
                   "test_mask_path=[" + testFile.getAbsolutePath() + "] " +
                   "pixel object_(iou=0.5) object_(varying_iou) " +
                   "minimum_iou_threshold=0.50 maximum_iou_threshold=1 increment_of_iou_threshold=0.05 " +
                   "show_summary_graph minimum_size_for_objects=0 minimum_distance_to_border=0")

            // Fermer les images ouvertes
            IJ.run("Close All")
        }
    }
}

println "Done"



import ij.IJ
import java.io.File
import ij.io.DirectoryChooser
