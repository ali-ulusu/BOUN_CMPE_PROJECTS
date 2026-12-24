tokens_list = [[('11,8087,9161', 'NUMBER_CONST', 1), ('o', 'KEYWORD', 1), ('print', 'KEYWORD', 1), ('suru', 'KEYWORD', 1), ('.', 'DOT', 1)], [('2', 'NUMBER_CONST', 2), ('o', 'KEYWORD', 2), ('print', 'KEYWORD', 2), ('suru', 'KEYWORD', 2), ('.', 'DOT', 2)], [('92,1053,6876', 'NUMBER_CONST', 3), ('kakeru', 'OPERATOR', 3), ('1', 'NUMBER_CONST', 3), ('o', 'KEYWORD', 3), ('print', 'KEYWORD', 3), ('suru', 'KEYWORD', 3), ('.', 'DOT', 3)], [('kaikakko', 'PARENTHESIS', 4), ('2', 'NUMBER_CONST', 4), ('kakeru', 'OPERATOR', 4), ('3', 'NUMBER_CONST', 4), ('tojikakko', 'PARENTHESIS', 4), ('o', 'KEYWORD', 4), ('print', 'KEYWORD', 4), ('suru', 'KEYWORD', 4), ('.', 'DOT', 4)], [('3', 'NUMBER_CONST', 5), ('o', 'KEYWORD', 5), ('print', 'KEYWORD', 5), ('suru', 'KEYWORD', 5), ('.', 'DOT', 5)], [('34,0215,6120', 'NUMBER_CONST', 6), ('o', 'KEYWORD', 6), ('print', 'KEYWORD', 6), ('suru', 'KEYWORD', 6), ('.', 'DOT', 6)], [('kaikakko', 'PARENTHESIS', 7), ('1', 'NUMBER_CONST', 7), ('tojikakko', 'PARENTHESIS', 7), ('tasu', 'OPERATOR', 7), ('23,4882,5659', 'NUMBER_CONST', 7), ('tasu', 'OPERATOR', 7), ('3', 'NUMBER_CONST', 7), ('o', 'KEYWORD', 7), ('print', 'KEYWORD', 7), ('suru', 'KEYWORD', 7), ('.', 'DOT', 7)], [('3', 'NUMBER_CONST', 8), ('tasu', 'OPERATOR', 8), ('2', 'NUMBER_CONST', 8), ('o', 'KEYWORD', 8), ('print', 'KEYWORD', 8), ('suru', 'KEYWORD', 8), ('.', 'DOT', 8)], [('46,2552,9417', 'NUMBER_CONST', 9), ('o', 'KEYWORD', 9), ('print', 'KEYWORD', 9), ('suru', 'KEYWORD', 9), ('.', 'DOT', 9)], [('3', 'NUMBER_CONST', 10), ('o', 'KEYWORD', 10), ('print', 'KEYWORD', 10), ('suru', 'KEYWORD', 10), ('.', 'DOT', 10)]]
symbol_table = dict()
intermediate_table = list()
def expression_parse_helper(expression_, symbol_table_, line_number): #bu fonksiyonun amacı, ana döngü içerisinde oluşturduğum expression'ları parser'ın sırasını kolayca takip edebileceği bir listeye dönüştürmek
    parse_list = list() #parser fonksiyonunu işini kolaylaştırmak için
    list_for_executor = list() #ana döngüde intermediate_table oluştururken
    for token in expression_:
        if token[1] == "IDENTIFIER":
            if token[0] not in symbol_table_:
                raise Exception(f"Compile error line_no={line_number}") #eğer token identifier ise ama deklere edilmemişse hata vermeliyim
            else:
                if symbol_table_[token[0]]["type"] == "seisu":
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
            kakeru_index = expression_list_.index("kakeru") #ödevde bölme gibi çarpma ile denk bir operatör yok o yüzden çarpmaları soldan da kontrol edebilirim.  bu sebeple index kullanabilirim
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





for line_index in range(len(tokens_list)):
    if tokens_list[line_index][1][0] == "wa":
        if len(tokens_list[line_index]) != 6: #eğer bu satırdaki token sayısı 6'ya eşit değilse satırda kesinlikle hata vardır.
            raise Exception(f"Compile error line_no={line_index + 2}") #line index +2 olmasının sebebi ilk satırı token'lara dahil etmememizden kaynaklanan bir satır kaymasının olması
        else:
            if tokens_list[line_index][2][1] == "TYPE" and tokens_list[line_index][3][0] == "de" and tokens_list[line_index][4][0] == "aru" and tokens_list[line_index][0][1] == "IDENTIFIER":
                if tokens_list[line_index][0][0] not in symbol_table:
                    symbol_table[tokens_list[line_index][0][0]] = {"type": tokens_list[line_index][2][0], "line_of_declaration": line_index+2} #eğer satırın biçimi bir declaration satırı biçimindeyse o zaman symbol table'a satırın numarası ve değişkenin tipini koyuyorum
                    instructions_dict = dict()
                    instructions_dict["stat"] = "DECLARATION"
                    instructions_dict["variable"] = tokens_list[line_index[0][0]]
                    instructions_dict["type"] = symbol_table[tokens_list[line_index][0][0]]["type"]
                    instructions_dict["line_of_declaration"] = line_index + 2
                    intermediate_table.append(instructions_dict)
                    continue
                else:
                    raise Exception(f"Compile error line_no={line_index + 2}") #eğer daha önce deklere edilmişse Exception
            else:
                raise Exception(f"Compile error line_no={line_index + 2}") #eğer bu satırın biçimi olması gerektiği gibi değilse veya başındaki token bir değişken değilse

    elif tokens_list[line_index][1][0] == "no":
        if len(tokens_list[line_index]) < 8:
            raise Exception(f"Compile error line_no={line_index + 2}")
        else:
            if tokens_list[line_index][2][0] == "atai" and tokens_list[line_index][3][0] == "wa" and tokens_list[line_index][-3][0] == "de" and tokens_list[line_index][-2][0] == "aru" and tokens_list[line_index][0][1] == "IDENTIFIER": #eğer assignment biçimlerine uyuyorsa expression ksımını kontrol ettikten sonra ona uygun instruct. kısmı ve symbol table ile kontrol etme kısmını yazacağım
                expression = tokens_list[line_index][4:-3]
                parse_helper_out = expression_parse_helper(expression, symbol_table, line_index + 2)
                expression_list = parse_helper_out[0]
                if expression_parser(expression_list, line_index+1) != symbol_table[tokens_list[line_index][0][0]]["type"]: #eğer baştaki identifier'ın türü parser kullanarak expression'dan elde ettiğimiz türle aynı değilse compile error fırlat
                    raise Exception(f"Compile error line_no={line_index + 2}")
                else:
                    #3)instructions list
                    instructions_dict = dict()
                    instructions_dict["stat"] = "ASSIGNMENT"
                    instructions_dict["target_variable"] = tokens_list[line_index][0][0]
                    instructions_dict["expr"] = parse_helper_out[1]
                    instructions_dict["line_of_assignment"] = line_index + 2
                    intermediate_table.append(instructions_dict)
            else:
                raise Exception(f"Compile error line_no={line_index +2}")
    elif tokens_list[line_index][-2][0] == "suru":
        if len(tokens_list[line_index]) < 5:
            raise Exception(f"Compile error line_no={line_index + 2}")
        else:
            if tokens_list[line_index][-3][0] == "print" and tokens_list[line_index][-4][0] == "o":
                expression = tokens_list[line_index][:-4] #expression'ının sınırları
                parse_helper_out = expression_parse_helper(expression, symbol_table, line_index + 2) #kodu daha verimli hale getirebilmek amacıyla parse_helper_out adında bir tuple tanımladım
                expression_list = parse_helper_out[0]
                expression_parser(expression_list, line_index+2) #burada sadece fonksiyonu çağırıyorum eğer hata varsa onu compiler error olarak versin
                instructions_dict = dict()
                instructions_dict["stat"] = "PRINT"
                instructions_dict["expr"] = parse_helper_out[1]
                instructions_dict["line_of_print"] = line_index + 2
                intermediate_table.append(instructions_dict)
            else:
                raise Exception(f"Compile error line_no={line_index + 2}")
    else:
        raise Exception(f"Compile error line_no={line_index + 2}")
