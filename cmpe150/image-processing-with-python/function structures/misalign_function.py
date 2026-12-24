
def transpoze_list(inList):
    height = len(inList)
    width = len(inList[0])
    transpozed = list()
    for c in range(width):
        new_row = list()
        for r in range(height):
            new_row.append(inList[r][c])
        transpozed.append(new_row)
    return transpozed

img_matrix = [
    [1, 2, 3, 4, 5],
    [6, 7, 8, 9, 10],
    [11, 12, 13, 14, 15]
]

def misalign(image_matrix):
    temp_list = transpoze_list(image_matrix)
    for i in range(len(temp_list)):
        if i % 2 == 1:
            temp_list[i].reverse()
    return transpoze_list(temp_list)
print(misalign(img_matrix))

