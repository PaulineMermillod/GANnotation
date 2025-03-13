
def entry = getProjectEntry()
def name = entry.getImageName()
def time = null
def method = null  
def density = null


if (entry.containsMetadata("annotation_time")) {
    time = entry.getMetadataValue("annotation_time")
}

if (entry.containsMetadata("annotation_method")) {
    method = entry.getMetadataValue("annotation_method")
}

if (entry.containsMetadata("density")) {
    density = entry.getMetadataValue("density")
}

def annotations = getAnnotationObjects()
def size = annotations.size()

print name+", "+time+", "+method+", "+density+", "+size