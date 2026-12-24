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

def sort_columns(image_matrix):
    temp_list = transpoze_list(image_matrix)
    for el in temp_list:
        el.sort()
    return transpoze_list(temp_list)

img_matrix = [
    [15, 14, 13, 12, 4],
    [10, 9, 8, 7 , 6],
    [20, 4, 3, 2, 1]
]

print(sort_columns(img_matrix))

a = [[10, 4, 3, 2, 1], 
     [15, 9, 8, 7, 4], 
     [20, 14, 13, 12, 6]]