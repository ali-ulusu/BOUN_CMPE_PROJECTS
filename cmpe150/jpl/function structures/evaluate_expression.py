memory = dict()

#DİKKAT!!! ÇARPIM VE PARANTEZLERDE SAĞDAN SOLA ŞEKLİNDE BİR DURUM TAKİP EDİLMİYOR!!! bunarın yerlerini list indexing ve for döngüleriyle tespit edebilirim
def evaluate_expression(expression_list_, line_number, memory): #evaluate_expression adında bir fonksiyon oluşturdum. fonksiyon recursive çağrılarla değer hesabı yapıyor ve bir eleman kalınca da o değeri döndürüyor
    for i in range(len(expression_list_)):
        if expression_list_[i] in memory:
            if type(memory.get(expression_list_[i])) == type(""):
                expression_list_[i] = f"-{memory.get(expression_list_[i])}-"
            else:
               expression_list_[i] = str(memory.get(expression_list_[i]))
        else:
            continue

    if len(expression_list_) == 1: #base condition: eğer tek bir eleman kaldıysa listede bu değeri döndürüyorum
        if expression_list_[0].startswith("-") and expression_list_[0].endswith("-"):
            return expression_list_[0]
        else:
            return expression_list_[0].replace(",","")

    if "kaikakko" not in expression_list_ and "tojikakko" not in expression_list_: #eğer listede parantezli bir yapı yoksa (sadece çarpma veya toplama varsa)
        if "kakeru" in expression_list_:
            for token_index in range(len(expression_list_) - 1, -1,-1):  # sondan ilk kakeru'nun index'ini bulmak için böyle bir for döngüsüyle geziyorum (ki sağdan sola önceliği koruyabileyim)
                if expression_list_[token_index] == "kakeru":
                    kakeru_index = token_index
                    break
            element_before = expression_list_[kakeru_index - 1]
            element_after = expression_list_[kakeru_index + 1]
            if element_before[0] != "-" and element_after[0] == "-":
                num_val = int(element_before.replace(",",""))
                str_val = element_after[1:-1]
                if num_val*len(str_val) > 10000: #burada string'in kendisi ile çarpmak süreyi çok uzatabileceği için string'in uzunlupu ile çarpıyorum
                    raise Exception(f"Runtime error line_no={line_number}")
                else:
                    new_list = expression_list_[:kakeru_index - 1] + [f"-{num_val*str_val}-"] + expression_list_[kakeru_index + 2:]
                    return evaluate_expression(new_list, line_number, memory)
            elif element_before[0] != "-" and element_after[0] != "-" :
                num_val1 = int(element_before.replace(",",""))
                num_val2 = int(element_after.replace(",", ""))
                if len(str(num_val1*num_val2)) > 10: #çarpım durumunda boyut aşılırsa raise exception yapıyorum
                    raise Exception(f"Runtime error line_no={line_number}")
                else:
                    resultant_number = str(num_val1 * num_val2)
                    new_list = expression_list_[:kakeru_index - 1] + [resultant_number] + expression_list_[kakeru_index + 2:]
                    return evaluate_expression(new_list, line_number, memory)
        else:
            if "tasu" in expression_list_:
                for token_index in range(len(expression_list_) - 1, -1, -1): #sondan ilk tasu'nun index'ini bulmak için böyle bir for döngüsüyle geziyorum (ki sağdan sola önceliği koruyabileyim)
                    if expression_list_[token_index] == "tasu":
                        tasu_index = token_index
                        break
                element_before = expression_list_[tasu_index - 1]
                element_after = expression_list_[tasu_index + 1]
                if element_before[0] == "-" and element_after[0] == "-":
                    str_val1 = element_before[1:-1]
                    str_val2 = element_after[1:-1]

                    if len(str_val1+str_val2) > 10000:
                        raise Exception(f"Runtime error line_no={line_number}")
                    else:
                        new_list = expression_list_[:tasu_index - 1] + [f"-{str_val1+str_val2}-"] + expression_list_[tasu_index + 2:]
                        return evaluate_expression(new_list,line_number, memory)
                elif element_before[0] != "-" and element_after[0] != "-":
                    num_val1 = int(element_before.replace(",",""))
                    num_val2 = int(element_after.replace(",", ""))
                    if len(str(num_val1+num_val2)) > 10:
                        raise Exception(f"Runtime error line_no={line_number}")
                    else:
                        resultant_number = str(num_val1 + num_val2)
                        new_list = expression_list_[:tasu_index - 1] + [resultant_number] + expression_list_[tasu_index + 2:]
                        return evaluate_expression(new_list,line_number, memory)

    else:
        start_index = expression_list_.index("kaikakko") #kaikakko'nun bulunduğu index'i başlangıç, tojikakko'nun bulunduğu index'i bitiş indeksi olarak belirliyorum
        end_index = expression_list_.index("tojikakko")
        expression_inside = evaluate_expression(expression_list_[start_index + 1: end_index], line_number, memory)
        new_list = expression_list_[:start_index] + [expression_inside] + expression_list_[end_index + 1:] #eğer parantezlerin içi seisu dönderiyorsa o parantezli kısmı silip yerine NUM yazıyorum
        return evaluate_expression(new_list , line_number, memory)



liste = ["kaikakko", "2", "kakeru" ,"2" ,"kakeru" ,"-Joining-","tasu" ,"-the-", "tojikakko", "tasu", "-Boğaziçi-", "tasu", "-University-" ,"tasu", "-Computer-"]
liste2= ["kaikakko", "2", "tasu", "2","tojikakko", "kakeru", "5"]
print(evaluate_expression(liste2,8,memory))