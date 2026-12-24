inp_filename, operation, out_filename = input().split()
# DO_NOT_EDIT_ANYTHING_ABOVE_THIS_LINE
def read_imagefile(inFile): #readimagefile fonksiyonu, open kısmı aşağıda halledildiği için doğrudan okuma kısmına geçiyorum
    first_line = inFile.readline().split() #ilk satırı okuyorum ve code, width height ve max_level değerlerini okuyorum
    code = first_line[0]
    width = int(first_line[1])
    height = int(first_line[2])
    max_level = int(first_line[3])
    pgm_data = inFile.read() #pgm verisinin ilk satır dışında kalan kısmını okuyorum
    tokens = pgm_data.split() #pgm_data'dan tokenleri üretiyorum
    image_matrix = list()
    n = 0
    for i in range(height): #satırlar için
        row_list = list() #bir satırın içindeki sayıları içeren liste
        for j in range(width): #sütunlar için
            row_list.append(int(tokens[n])) #böyle iç içe for döngüleriyle tokenlerdeki her elemanı sayıya çevirip image_matrix'e koyuyorum
            n += 1
        image_matrix.append(row_list)
    return image_matrix #oluşturduğum image_matrix'i return ediyorum

def write_imagefile(outFile, image_matrix): #dosya yazma fonksiyonu, open kısmı aşağıda halledildiği için doğrudan yazmaya geçiyorum
    height = len(image_matrix)
    width = len(image_matrix[0])
    outFile.write(f"P2 {width} {height} 255\n") #uzunluk ve genişlik değerlerini image_matrix'ten len ile elde edip ilk satıra fstring kullanarak yazıyorum
    for i in range(height): #satırlar
        for j in range(width): #sütunlar
            outFile.write(f"{image_matrix[i][j]} ") #kalan kısmı da satır ve sütun index'lerini kullanarak yazıyorum (description kısmında i ve j kullanıldığı için i, j tercih ettim)
        outFile.write("\n") #her satırdan sonra satır atla

def transpoze_list(inList): #bir matrisin transpozunu oluşturan fonksiyon, bu fonksiyonu sort_columns ve misalign fonksiyonlarında yardımcı olması için oluşturdum
    height = len(inList)
    width = len(inList[0])
    transpozed = list()
    for c in range(width): #sütunlar için 
        new_row = list() #yeni satır listesi, bu bu sefer eski listenin sütun değerlerinden oluşacak
        for r in range(height): #satırlar için
            new_row.append(inList[r][c]) #ters bir döngü oluşturup yeni listeye eski listenin elemanlarını öyle koyuyorum, bu döngüde önce column, sonra row geliyor ki tersi olsun
        transpozed.append(new_row)
    return transpozed #matrisin transpozunu döndür

def misalign(image_matrix): #misalign fonksiyonu
    temp_list = transpoze_list(image_matrix) #önce image_matrix'in transpozunu alıyorum
    for i in range(len(temp_list)): #temp_list'teki her satır için (bu bizim image_matrix'in her sütununa tekabül ediyor)
        if i % 2 == 1:
            temp_list[i].reverse() #sütun indeksi tek sayı olan sütun listelerini reverse kullanarak tersine çeviriyorum
    return transpoze_list(temp_list) #daha sonra tekrar transpoz alıyorum ve eski haline çevirmiş oluyorum

def sort_columns(image_matrix): #sort_columns fonksiyonu
    temp_list = transpoze_list(image_matrix) #transpozunu alıyorum
    for el in temp_list:
        el.sort() #bu sefer temp_list'teki her elemanı sort kullanarak sıralıyorum
    return transpoze_list(temp_list) #tekrar transpoz alarak orijinal listeye geri çeviriyorum

def replace_list_elements(list1, list2, beginning_index, last_index): #sort_rows_border için oluşturduğum yardımcı fonksiyon, bu fonksiyon bir listenin belirli index'ler arasındaki değerlerini başka bir listenin değerleri ile değiştiriyor
    j = 0
    for i in range(beginning_index, last_index):
        list1[i] = list2[j]
        j += 1 #bu fonksiyon yerine sort_rows_border içinde doğrudan list slicing de kullanılabilir ama ben bunu yapmayı tercih ettim
               # bu fonksiyon biraz tehlikeli duruyor olabilir ancak begininning index ve last index arasının uzunluğu ile list2'nin uzunluğu sort_rows'tan aynı gelecek


def sort_rows_border(image_matrix): #sort_rows_border fonksiyonu
    height = len(image_matrix)
    width = len(image_matrix[0])
    for row in range(height): #her satır için
        will_sort = True #will_sort_değişkeni, bir noktaya gelindiğinde o noktanın satır sıralamasına dahil edilip edilmeyeceğini kontrol ediyor
        last_zero_index = -1 #last_zero_index en son sınırın yerini belirliyor, böylece o sınırdan sonraki değerleri sıralamaya dahil ediyorum
        for column in range(width):
            if image_matrix[row][column] == 0 or column == width-1: #eğer mevcut değer 0 ise veya satırın en son değeriyse
                if will_sort == True: 
                    if image_matrix[row][column] == 0: #eğer will_sort önceden True ise ve şimdiki değer sıfır ise bir sınır ile karşılaşmışımdır, o zaman yeni bir içeriyi sıraladığım yeni bir liste oluşturup o listenin değerleri ile mevcut listenin değerlerini değiştireceğim
                        list1 = sorted(image_matrix[row][last_zero_index+1:column]) #önceki border'dan bu index'e kadar olan değerleri sort edip yeni bir listeye ata
                        replace_list_elements(image_matrix[row], list1, last_zero_index+1, column) #replace_list_elements kullanarak mecut listenin değerlerini değiştir
                    else:
                        list1 = sorted(image_matrix[row][last_zero_index+1: column+1]) #eğer will_sort True ise ve satırın sonuna geldiysem bu sefer mevcut değeri de alarak sıralama işlemi yapıyorum
                        replace_list_elements(image_matrix[row], list1, last_zero_index+1, column+1)
                    will_sort = False #bu işlemlerden sonra sınırın içine gireceğim içn will_sort değerini False yapıyorum
                else:
                    continue #eğer will_sort False ise mevcut değer sınırın içindeki bir siyah pixel'dir, bu durumda bir şey yapmaya gerek yok, atla
            elif image_matrix[row][column] != 0: #eğer mevcut değer 0 değilse
                if will_sort == True: #eğer will_sort True ise bu değer rastgele bir renk pixel'idir. bir şey yapmaya gerek yok, atla
                    continue
                else:
                    last_zero_index = column-1 #eğer will_sort False ise mevcut değer bir sınıran hemen sonraki pikseldir. last_zero_index'i güncelle, will_sort'u True yap ve devam et
                    will_sort = True
    return image_matrix #değiştirdiğin image matrix'ini çevir
                        #NOT: ben burada ödev formunda da yazılmış olduğu üzere her satırın en son elemanını da sort kısmına ekledim, bize sağlanan dosyada en son değer sorting'e dahil edilmemiş ve bunun bir hata olduğu belirtilmiş, ödev kontrolünde bu durumun göz önüne alınmasından mutluluk duyarım

def matrix_copy(inMatrix): #bu fonksiyon image_matrix'in 2 derinliğe kadar inen bir kopyasını oluşturur, convolution içnde mevcut image_matrix'i değiştirmek istemediğim için bir deepcopy'sini oluşturuyorum
    copied_list = list()
    for el in inMatrix:
        if type(el) != type(list()):
            copied_list.append(el)
        else:
            temp_list = list()
            for el2 in el:
                temp_list.append(el2)
            copied_list.append(temp_list)
    return copied_list

def zero_padding(image_matrix): #bu fonksiyon image_matrix'in çevresini bir 0 kaplaması yapari convolution için yarrdımcı fonksiyondur
    new_matrix = matrix_copy(image_matrix) #image_matrix'in kopyasını oluşturdum
    height = len(new_matrix)
    width = len(new_matrix[1])
    for r in range(height): #her satır için
        new_matrix[r] = [0] + new_matrix[r] + [0] #list concatenation kullanarak her satırın başına ve sonuna 0 ekliyorum
    zero_row = [[0 for _ in range(width+2)]]
    new_matrix =  zero_row + new_matrix + zero_row #matrisin en başına ve en sonuna 0'lardan oluşan satırlar ekliyorum
    return new_matrix #oluşan yeni. matrisi çevir

def matrix_convolution_sum(matrix1, matrix2): #bu fonksiyon iki matrix'in değerlerini elementwise çarparak bir sum değeri döndürür, convolution için yardımcı fonksiyondur
    sum = 0
    for i in range(len(matrix1)):
        for j in range(len(matrix1[0])):
            sum += matrix1[i][j]*matrix2[i][j] #matrix1 ve matrix2'deki üst üste gelen her değeri birbiriyle çarpar ve sum değerine ekler
    if sum > 255: #eğer sum değeri 255'ten büyük gelirse 255'e sınırlar
        sum = 255
    elif sum < 0: #eğer sum değeri negatif çıkarsa 0'a sınırlar
        sum = 0
    return sum #sum değerini çevirir

def matrix_cut(row1_index,row2_index, column1_index, column2_index, matrix): #bu fonksiyon bir matrisin belli bir kısmını kesmemizi sağlar, böylece daha sonrasında matrix_convolution_sum kullanarak kernel ile işlem yapabilelim
    matrix_part = list() #oluşturacağımız matrix parçası
    for i in range(row1_index, row2_index): #başlangıç ve bitiş indeksleri arasındaki satırlar için
        matrix_part_row = list() #matris parçasının her satırının içeriği
        for j in range(column1_index, column2_index): #başlangıç ve bitiş indeksleri arasındaki sütunlar için
            matrix_part_row.append(matrix[i][j]) #ilgili değerleri matrix_part_row'a ekle, sonra bu listeyi de matrix_part'a ekle
        matrix_part.append(matrix_part_row)
    return matrix_part

def convolution(image_matrix, kernel): #convolution fonksiyonu
    height = len(image_matrix) 
    width = len(image_matrix[1]) #uzunluk ve genişlik değerleri
    new_matrix = list() #fonksiyonun return edeceği yeni matrix
    zero_padded_matrix = zero_padding(image_matrix) #image_matrix'inin etrafını 0'lar ile kapladım
    for row in range(height):
        sublist = list() #yeni matrix'e ekleyeceğim her bir satır listesi
        for column in range(width):
            sublist.append(matrix_convolution_sum(matrix_cut(row, row+3, column, column+3, zero_padded_matrix), kernel)) #burada her bir index değeri için önce o noktadan 3'e 3'lük bir matrix parçası kesiyorum (matrix_cut), o nokta ile kernel arasında çarpıp toplama işlemi yapıyorum (matrix_convolution_sum) ve oluşan değeri sublist'e ekliyorum
        new_matrix.append(sublist) #oluşan satırı yeni matrix'e ekliyorum
    return new_matrix

# DO_NOT_EDIT_ANYTHING_BELOW_THIS_LINE
f = open(inp_filename, "r")
img_matrix = read_imagefile(f)
f.close()

if operation == "misalign":
    img_matrix = misalign(img_matrix)

elif operation == "sort_columns":
    img_matrix = sort_columns(img_matrix)

elif operation == "sort_rows_border":
    img_matrix = sort_rows_border(img_matrix)

elif operation == "highpass":
    kernel = [
        [-1, -1, -1],
        [-1, 9, -1],
        [-1, -1, -1]
    ]
    img_matrix = convolution(img_matrix, kernel)

f = open(out_filename, "w")
write_imagefile(f, img_matrix)
f.close()