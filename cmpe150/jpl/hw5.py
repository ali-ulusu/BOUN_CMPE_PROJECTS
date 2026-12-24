import sys
import pickle
stage = sys.argv[1] #burada -compile stage'i mi yoksa executor mu onu alıyorum
input_file = sys.argv[2]
output_file = sys.argv[3]
keywords = ["wa", "o", "no", "atai", "de", "aru", "print", "suru", "tasu", "seisu", "moji-retsu", "kakeru", "kaikakko", "tojikakko", "puroguramu", "hajimeyo", "oware"]
operators = ["tasu", "kakeru"]
parentheses = ["kaikakko", "tojikakko"]
types = ["seisu", "moji-retsu"]
tokens_list = list()
symbol_table = dict()
intermediate_table = list()
value_memory = dict()

def string_in_correct_format(in_str): #bu fonksiyon - - arasına girilen bir stringin dil formatlarına uygun olup olmadığını konrol ediyor
    if "-" in in_str[1:-1]: #eğer içeride bir - varsa false ver
        return False
    elif len(in_str[1:-1]) > 10000:
        return False #eğer string'in uzunluğu 10000'den fazlaysa false ver, onun dışında True ver
    return True

def JPL_number_generator(str_number): #bu fonksiyon evaluate_expression'ın içinde oluşan sayısal değerleri tekrar virgüllü halde yazabilmemi sağlıyor
    str_list = [ch for ch in str_number]
    new_list = list()
    v = 0
    for ch in str_list[::-1]:
        if v == 4:
            new_list.append(",")
            new_list.append(ch)
            v = 1
        else:
            new_list.append(ch)
            v += 1
    new_list.reverse()
    return "".join(new_list)

def number_in_correct_format(in_str): #bu fonksiyon girilen bir sabit sayının ödevde belirtilen dil formatlarına uyup uymadığını kontrol ediyor
    if in_str == "0": #eğer sayı sıfırsa True ver
        return True
    elif in_str.startswith("0"): #eğer sayı 0 değilse ve 0 ile başlıyorsa False ver
        return False
    elif in_str.endswith(","): #eğer sayı , ile bitiyorsa false ver
        return False
    if len(in_str) <= 4:
        if "," in in_str:
            return False
        else:
            return True if in_str.isdigit() else False #eğer sayı 5 basamaktan küçükse içinde virgül olmamalı onu kontrol ediyorum
    else:
        digit_list = in_str.split(",") #eğer sayı 5 basamak ve üstüyse o zaman sayı stringini ,'lerden ayırıyorum ve oluşan listenin ilk elemanı harici elemanlarına bakıyorum, eğer onların basamak sayısı 4'ten farklıysa false ver
        for digits in digit_list[1:]:
            if len(digits) != 4:
                return False
            else:
                if not digits.isdigit():
                    return False
        if len(digit_list[0]) > 4: #eğer ilk virgülden önce 4 basamaktan fazla basamak varsa o zaman yine false ver
            return False
        else:
            if len(in_str.replace(",","")) > 10: #eğer , kurallarına uyuyorsa bir de sayı uzunluğunu test et, eğer sayı uzunluğu virgüller haricinde 10'u geçiyorsa yine error ver
                return False
            return True if digit_list[0].isdigit() else False


def tokenizer_helper(line, line_number):
    clean_line = line.rstrip('\n')
    if not clean_line:
        raise Exception(f"Compile error line_no={line_number}") #boş satırda exception
    tokens = []
    current_token = ""
    inside_string = False
    for char in clean_line:
        if char == "-":
            # SENARYO 1: Zaten string içindeyiz ("-hello-"). Tire stringi kapatır.
            if inside_string:
                inside_string = False
                current_token += char

            elif current_token == "moji":
                current_token += char
                # inside_string DEĞİŞMEZ (False kalır)

            # SENARYO 3: String dışındayız ve tamponda başka bir şey var (örn: "x-")
            # veya tampon boş ("-"). Bu yeni bir string başlangıcıdır.
            else:
                inside_string = True
                current_token += char
        # --- BOŞLUK (SPACE) KONTROLÜ ---
        elif char == " ":
            if inside_string:
                # String içindeki boşlukları koru
                current_token += char
            else:
                # String dışındaki boşluk ayraçtır.
                if current_token == "":
                    # EĞER TAMPON BOŞSA VE BOŞLUK GELDİYSE -> ÇİFT BOŞLUK VAR DEMEKTİR.
                    # Kural: "If there is zero space or more than one space" (Source: 190)
                    raise Exception(f"Compile error line_no={line_number}")
                tokens.append(current_token)
                current_token = ""  # Tamponu sıfırla
        # --- DİĞER KARAKTERLER ---
        else:
            current_token += char
    if inside_string:
        raise Exception(f"Compile error line_no={line_number}") #satır sonunda string kapanmadıysa
    if current_token != "":
        tokens.append(current_token)
    else:
        if len(clean_line) > 0 and clean_line[-1] == " ": #satır boşluk ile bitiyorsa hata
            raise Exception(f"Compile error line_no={line_number}")
    if not tokens or tokens[-1] != ".": #son token . değilse
        raise Exception(f"Compile error line_no={line_number}")
    return tokens

def token_classifier(lexeme, line_number): #bu fonksiyon benim token'lerden oluşan listem için gerekli token'leri oluşturacak. Sonucunda lexeme'in kendisi, kategorisi ve hangi satırda olduğu bilgisini taşıyan tuple'lar oluşturacak
    if lexeme == ".":
        return (lexeme, "DOT", line_number) #eğer nokta ise
    elif lexeme in types:
        return (lexeme, "TYPE", line_number)  # eğer type ise
    elif lexeme.isalpha():
        if lexeme in keywords:
            if lexeme in operators:
                return (lexeme, "OPERATOR", line_number) #eğer operatörse operatör için tuple döndür
            elif lexeme in parentheses:
                return (lexeme, "PARENTHESIS", line_number) #eğer parantez ise
            else:
                return (lexeme, "KEYWORD", line_number) #eğer bunların dışındaki bir keyword ise
        else:
            if len(lexeme) > 10:
                raise Exception(f"Compile error line_no={line_number}") #eğer değişken adı 10'dan uzunsa
            for letter in lexeme:
                if not "a" <= letter <= "z" and not "A"<= letter <= "Z": #değişken adı sadece ingilizce karakterlerden oluşmalı.  bu satır ingilizce karakterleri kontrol etmek için
                    raise Exception(f"Compile error line_no={line_number}")
            return (lexeme.lower(), "IDENTIFIER", line_number)
    elif lexeme[0].isdigit(): #eğer lexeme bir sayı ile başlıyorsa dil kurallarından ötürü sadece sayı olabilir
        if number_in_correct_format(lexeme): #sayının formatını kontrol ediyorum
            return (lexeme, "NUMBER_CONST", line_number)
        else:
            raise Exception(f"Compile error line_no={line_number}")
    elif lexeme.startswith("-") and lexeme.endswith("-"): #eğer lexeme -string- formatındaysa bu string'in biçimini kontrol et
        if string_in_correct_format(lexeme):
            return (lexeme, "STR_CONST", line_number)
        else:
            raise Exception(f"Compile error line_no={line_number}")
    else:
        raise Exception(f"Compile error line_no={line_number}")

def expression_parse_helper(expression_, symbol_table_, line_number): #bu fonksiyonun amacı, ana döngü içerisinde oluşturduğum expression'ları parser'ın sırasını kolayca takip edebileceği bir listeye dönüştürmek, aynı zamanda executor kısmının kullanacağı değer listesini oluşturmak
    parse_list = list() #parser fonksiyonunu işini kolaylaştırmak için
    list_for_executor = list() #ana döngüde intermediate_table oluştururken
    for token in expression_:
        if token[1] == "IDENTIFIER":
            if token[0] not in symbol_table_:
                raise Exception(f"Compile error line_no={line_number}") #eğer token identifier ise ama deklere edilmemişse hata vermeliyim
            else:
                if symbol_table_[token[0]]["type"] == "seisu": #eğer değişkenin tipi seisu ise compiler tarafı için parse_list'e NUM ekliyorum, executor kısmı için ise değişkenin kendisini ekliyorum
                    parse_list.append("NUM")
                    list_for_executor.append(token[0])
                else:
                    parse_list.append("STR")
                    list_for_executor.append(token[0])
        elif token[1] == "NUMBER_CONST":
            parse_list.append("NUM")
            list_for_executor.append(token[0])
        elif token[1] == "STR_CONST":
            parse_list.append("STR")
            list_for_executor.append(token[0])
        elif token[1] == "KEYWORD" or token[2] == "DOT":
            raise Exception(f"Compile error line_no={line_number}") #eğer token bir sayı ise NUM adıyla, string ise STR adıyla bir listeye koyuyorum, işlem yapmak içn kakeru, tasu, kaikakko ve tojikakko'ya dokunmuyorum
        else:
            parse_list.append(token[0])
            list_for_executor.append(token[0])

    return parse_list ,list_for_executor

def expression_parser(expression_list_, line_number): #expression parser adında recursive bir fonksiyon oluşturdum, fonksiyon sağdan sola ve önceliklere dikkat ederek syntax kontrolü yapıyor. eğer expression uygun formatta değilse exception fırlatıyor
    if len(expression_list_) == 1: #base condition: eğer tek bir eleman kaldıysa listede bunu str mi num mu kontrol ediyorum ikisi de değilse exception fırlatıyorum
        if expression_list_[0] == "STR":
            return "moji-retsu"
        elif expression_list_[0] == "NUM":
            return "seisu"
        else:
            raise Exception(f"Compile error line_no={line_number}")

    if ("kaikakko" in expression_list_ and "tojikakko" not in expression_list_) or ("kaikakko" not in expression_list_ and "tojikakko" in expression_list_): #eğer sadece ( veya sadece ) varsa hata vermeli
        raise Exception(f"Compile error line_no={line_number}")
    elif "kaikakko" not in expression_list_ and "tojikakko" not in expression_list_: #eğer listede parantezli bir yapı yoksa (sadece çarpma veya toplama varsa)
        if "kakeru" in expression_list_:
            for token_index in range(len(expression_list_) - 1, -1,-1):  # sondan ilk kakeru'nun index'ini bulmak için böyle bir for döngüsüyle geziyorum (ki sağdan sola önceliği koruyabileyim)
                if expression_list_[token_index] == "kakeru":
                    kakeru_index = token_index
                    break
            if kakeru_index == 0 or kakeru_index == len(expression_list_) - 1:
                raise Exception(f"Compile error line_no={line_number}")
            if expression_list_[kakeru_index - 1] == "STR" and expression_list_[kakeru_index + 1] == "NUM":
                raise Exception(f"Compile error line_no={line_number}")
            elif expression_list_[kakeru_index - 1] == "STR" and expression_list_[kakeru_index + 1] == "STR":
                raise Exception(f"Compile error line_no={line_number}")
            elif expression_list_[kakeru_index - 1] == "NUM" and expression_list_[kakeru_index + 1] == "STR":
                new_list = expression_list_[:kakeru_index - 1] + ["STR"] + expression_list_[kakeru_index + 2:]
                return expression_parser(new_list, line_number)
            elif expression_list_[kakeru_index - 1] == "NUM" and expression_list_[kakeru_index + 1] == "NUM":
                new_list = expression_list_[:kakeru_index - 1] + ["NUM"] + expression_list_[kakeru_index + 2:] #burada str ve num çarpım durumlarını kontrol edip ona göre recurvie call'lar yapıyorum
                return expression_parser(new_list,line_number)
            else:
                raise Exception(f"Compile error line_no={line_number}")
        else:
            if "tasu" in expression_list_:
                for token_index in range(len(expression_list_) - 1, -1, -1): #sondan ilk tasu'nun index'ini bulmak için böyle bir for döngüsüyle geziyorum (ki sağdan sola önceliği koruyabileyim)
                    if expression_list_[token_index] == "tasu":
                        tasu_index = token_index
                        break
                if tasu_index == 0 or tasu_index == len(expression_list_) - 1:
                    raise Exception(f"Compile error line_no={line_number}")
                if expression_list_[tasu_index - 1] == "STR" and expression_list_[tasu_index + 1] == "NUM": #burada str ve num toplam durumlarını kontrol edip ona göre recursive call'lar yapıyorum
                    raise Exception(f"Compile error line_no={line_number}")
                elif expression_list_[tasu_index - 1] == "NUM" and expression_list_[tasu_index + 1] == "STR":
                    raise Exception(f"Compile error line_no={line_number}")
                elif expression_list_[tasu_index - 1] == "STR" and expression_list_[tasu_index + 1] == "STR":
                    new_list = expression_list_[:tasu_index - 1] + ["STR"] + expression_list_[tasu_index + 2:]
                    return expression_parser(new_list,line_number)
                elif expression_list_[tasu_index - 1] == "NUM" and expression_list_[tasu_index + 1] == "NUM":
                    new_list = expression_list_[:tasu_index - 1] + ["NUM"] + expression_list_[tasu_index + 2:]
                    return expression_parser(new_list,line_number)
                else:
                    raise Exception(f"Compile error line_no={line_number}")
            else:
                raise Exception(f"Compile error line_no={line_number}") #buradaki exception: eğer hiç operatör kalmadıysa ama yan yana NUM NUM gibi ifadeler kalıyorsa bu da bir hata vermeli

    elif "kaikakko" in expression_list_[expression_list_.index("kaikakko") + 1: expression_list_.index("tojikakko")] or "tojiakko" in expression_list_[expression_list_.index("kaikakko") + 1: expression_list_.index("tojikakko")]: #burada iç içe parantez var mı diye kontrol ediyorum
        raise Exception(f"Compile error line_no={line_number}")

    else:
        start_index = expression_list_.index("kaikakko") #kaikakko'nun bulunduğu index'i başlangıç, tojikakko'nun bulunduğu index'i bitiş indeksi olarak belirliyorum
        end_index = expression_list_.index("tojikakko")
        if expression_parser(expression_list_[start_index + 1: end_index], line_number) == "seisu":
            new_list = expression_list_[:start_index] + ["NUM"] + expression_list_[end_index + 1:] #eğer parantezlerin içi seisu dönderiyorsa o parantezli kısmı silip yerine NUM yazıyorum
            return expression_parser(new_list , line_number)
        elif expression_parser(expression_list_[start_index + 1: end_index], line_number) == "moji-retsu": #eğer parantezlerin içi moji-retsu dönderiyorsa parantezli ksımı silip yerine STR yazıyorum
            new_list = expression_list_[:start_index] + ["STR"] + expression_list_[end_index + 1:]
            return expression_parser(new_list, line_number)
        else:
            raise Exception(f"Compile error line_no={line_number}")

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

if stage == "-compile":
    with open(input_file, "r") as f_in:
        lines = f_in.readlines()
        if lines[0].rstrip("\n") != "Puroguramu o hajimeyo .":
            raise Exception(f"Compile error line_no=1")

        for line_number in range(1, len(lines)-1):
            line_list = list()
            words = tokenizer_helper(lines[line_number], line_number + 1)#lines[line_number].rstrip("\n").split(" ") #BURADA HATA VAR!!! BURAYI DAHA DETAYLI STRİNG İFADELERİNİ KORUYANA BİR HALE GETİRMELİYİM
            #if lines[line_number].rstrip("\n") == "": #eğer boş satır ise hata vermeli
             #   raise Exception(f"Compile error line_no={line_number+1}") #burada line_number +1 yapmamın sebebi ilk satırı tokenlara almadığım için satır kayması olması
            #if "" in words:
             #   raise Exception(f"Compile error line_no={line_number+1}") #eğer kelimeler arasında birden fazla boşluk varsa split yapınca böyle bir karakter düşecek. bunu görürsen exception fırlat
            #if words[-1] != ".":
             #   raise Exception(f"Compile error line_no={line_number+1}") #eğer satır sonunda . yoksa veya .'dan sonra boşluk varsa exception fırlat

            for lexeme in words:
                line_list.append(token_classifier(lexeme, line_number+1))
            tokens_list.append(line_list)

        for line_index in range(len(tokens_list)):
            if tokens_list[line_index][1][0] == "wa":
                if len(tokens_list[
                           line_index]) != 6:  # eğer bu satırdaki token sayısı 6'ya eşit değilse satırda kesinlikle hata vardır.
                    raise Exception(
                        f"Compile error line_no={line_index + 2}")  # line index +2 olmasının sebebi ilk satırı token'lara dahil etmememizden kaynaklanan bir satır kaymasının olması
                else:
                    if tokens_list[line_index][2][1] == "TYPE" and tokens_list[line_index][3][0] == "de" and tokens_list[line_index][4][0] == "aru" and tokens_list[line_index][0][1] == "IDENTIFIER":
                        if tokens_list[line_index][0][0] not in symbol_table:
                            symbol_table[tokens_list[line_index][0][0]] = {"type": tokens_list[line_index][2][0],
                                                                           "line_of_declaration": line_index + 2}  # eğer satırın biçimi bir declaration satırı biçimindeyse o zaman symbol table'a satırın numarası ve değişkenin tipini koyuyorum
                            instructions_dict = dict()
                            instructions_dict["stat"] = "DECLARATION"
                            instructions_dict["variable"] = tokens_list[line_index][0][0]
                            instructions_dict["type"] = symbol_table[tokens_list[line_index][0][0]]["type"] #type'ı değişkenin symbol table'daki type'ına eşitledim
                            instructions_dict["line_of_declaration"] = line_index + 2
                            intermediate_table.append(instructions_dict)
                            continue
                        else:
                            raise Exception(
                                f"Compile error line_no={line_index + 2}")  # eğer daha önce deklere edilmişse Exception
                    else:
                        raise Exception(
                            f"Compile error line_no={line_index + 2}")  # eğer bu satırın biçimi olması gerektiği gibi değilse veya başındaki token bir değişken değilse

            elif tokens_list[line_index][1][0] == "no":
                if len(tokens_list[line_index]) < 8:
                    raise Exception(f"Compile error line_no={line_index + 2}")
                else:
                    if tokens_list[line_index][2][0] == "atai" and tokens_list[line_index][3][0] == "wa" and tokens_list[line_index][-3][0] == "de" and tokens_list[line_index][-2][0] == "aru" and tokens_list[line_index][0][1] == "IDENTIFIER":  # eğer assignment biçimlerine uyuyorsa expression ksımını kontrol ettikten sonra ona uygun instruct. kısmı ve symbol table ile kontrol etme kısmını yazacağım
                        expression = tokens_list[line_index][4:-3]
                        parse_helper_out = expression_parse_helper(expression, symbol_table, line_index + 2)
                        expression_list = parse_helper_out[0]
                        if expression_parser(expression_list, line_index + 1) != symbol_table[tokens_list[line_index][0][0]]["type"]:  # eğer baştaki identifier'ın türü parser kullanarak expression'dan elde ettiğimiz türle aynı değilse compile error fırlat
                            raise Exception(f"Compile error line_no={line_index + 2}")
                        else:
                            # 3)instructions list
                            instructions_dict = dict()
                            instructions_dict["stat"] = "ASSIGNMENT"
                            instructions_dict["target_variable"] = tokens_list[line_index][0][0]
                            instructions_dict["expr"] = parse_helper_out[1]
                            instructions_dict["line_of_assignment"] = line_index + 2
                            intermediate_table.append(instructions_dict)
                    else:
                        raise Exception(f"Compile error line_no={line_index + 2}")
            elif tokens_list[line_index][-2][0] == "suru":
                if len(tokens_list[line_index]) < 5:
                    raise Exception(f"Compile error line_no={line_index + 2}")
                else:
                    if tokens_list[line_index][-3][0] == "print" and tokens_list[line_index][-4][0] == "o":
                        expression = tokens_list[line_index][:-4]  # expression'ının sınırları
                        parse_helper_out = expression_parse_helper(expression, symbol_table,
                                                                   line_index + 2)  # kodu daha verimli hale getirebilmek amacıyla parse_helper_out adında bir tuple tanımladım
                        expression_list = parse_helper_out[0]
                        expression_parser(expression_list,line_index + 2)  # burada sadece fonksiyonu çağırıyorum eğer hata varsa onu compiler error olarak versin
                        instructions_dict = dict()
                        instructions_dict["stat"] = "PRINT"
                        instructions_dict["expr"] = parse_helper_out[1]
                        instructions_dict["line_of_print"] = line_index + 2
                        intermediate_table.append(instructions_dict)
                    else:
                        raise Exception(f"Compile error line_no={line_index + 2}")
            else:
                raise Exception(f"Compile error line_no={line_index + 2}")
        if lines[-1].rstrip("\n") == "":
            raise Exception(f"Compile error line_no={len(lines)-1}")
        if lines[-1].rstrip("\n") != "Puroguramu o oware .":#eğer kod belirtilen yapılarla başlamıyorsa exception fırlatacak (belki diğerlerini bunun koşuluna bağlayabilirim)
            raise Exception(f"Compile error line_no={len(lines)}")

    with open(output_file, "wb") as f_out:
        pickle.dump(intermediate_table, f_out)

elif stage == "-execute":
    with open(input_file, "rb") as f_in:
        intermediate_table = pickle.load(f_in)

    with open(output_file,"w") as f_out:
        for line in intermediate_table:
            if line["stat"] == "DECLARATION":
                if line["type"] == "seisu":
                    value_memory[line["variable"]] = 0
                else:
                    value_memory[line["variable"]] = ""
            elif line["stat"] == "ASSIGNMENT":
                evaluated_Expression = evaluate_expression(line["expr"], line["line_of_assignment"], value_memory)
                if evaluated_Expression.startswith("-") and evaluated_Expression.endswith("-"):
                    value_memory[line["target_variable"]] = evaluated_Expression[1:-1]
                else:
                    value_memory[line["target_variable"]] = int(evaluated_Expression)
            else:
                evaluated_Expression = evaluate_expression(line["expr"], line["line_of_print"], value_memory)
                if evaluated_Expression.startswith("-") and evaluated_Expression.endswith("-"):
                    f_out.write(evaluated_Expression+"\n")
                else:
                    f_out.write(JPL_number_generator(evaluated_Expression) + "\n")

