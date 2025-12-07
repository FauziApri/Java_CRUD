import java.util.*;
import java.io.*;
import java.time.Year;

public class Main {
    public static void main(String[] args) throws IOException {
        
        Scanner user = new Scanner(System.in);
        String pilih;
        boolean isLanjutkan = true; 

        while (isLanjutkan) {
            System.out.println("Database Perpustakaan\n");
            System.out.println("1.\tLihat Seluruh Buku");
            System.out.println("2.\tCari Data Buku");
            System.out.println("3.\tTambah Data Buku");
            System.out.println("4.\tUbah Data Buku");
            System.out.println("5.\tHapus Data Buku");
            System.out.println("6.\tExit");

            System.out.print("\n\nPilihan Anda : ");
            pilih = user.next();

            switch (pilih) {
                case "1" :
                    System.out.println("\nLIST SELURUH BUKU\n");
                    tampilkanData();
                    break;
                case "2" :
                    System.out.println("\nCARI BUKU\n");
                    cariData();
                    break;
                case "3" :
                    System.out.println("\nTAMBAH DATA BUKU\n");
                    tambahData();
                    break;
                case "4" :
                    System.out.println("\nUBAH DATA BUKU\n");
                    updateData();
                    break;
                case "5" :
                    System.out.println("\nHAPUS BUKU\n");
                    deleteData();
                    break;
                case "6" :
                    break;

                default :
                    System.err.println("\nInput anda tidak ditemukan\nSilahkan pilih [1-6]");
            }

            if (pilih.equals("6")) {
                isLanjutkan = false;
                System.out.println("\n\tExit Program");
                System.out.println("    --------------------");
                System.out.println("\tTerima Kasih");
                System.out.println("    --------------------");
            } else {
                isLanjutkan = getYesNo("Apakah anda ingin melanjutkan ?");
            }
        }
        
        
        
    }
    

    private static void tampilkanData() throws IOException {

        FileReader fileInput;
        BufferedReader bufferInput;

        try {
            fileInput = new FileReader("database.txt");
            bufferInput = new BufferedReader(fileInput);
        } catch (Exception e) {
            System.err.println("Database tidak ditemukan");
            System.err.println("Silahkan tambah data terlebih dahulu");
            tambahData();
            return;
        }

        
        System.out.println("---------------------------------------------------------------------------------------------");
        System.out.println("| No |\tTahun |\tPenulis               |\tPenerbit              |\tJudul Buku            |");
        System.out.println("---------------------------------------------------------------------------------------------");
        
        String data = bufferInput.readLine();
        int nomorData = 0;
        
        while(data != null) {
            nomorData++;
            StringTokenizer stringtoken = new StringTokenizer(data,",");

            stringtoken.nextToken();
            System.out.printf("| %2d ", nomorData);
            System.out.printf("|\t%4s  ",stringtoken.nextToken());
            System.out.printf("|\t%-20s  ",stringtoken.nextToken());
            System.out.printf("|\t%-20s  ",stringtoken.nextToken());
            System.out.printf("|\t%-20s  |",stringtoken.nextToken());
            System.out.print("\n");

            data = bufferInput.readLine();
        }
        
        System.out.println("---------------------------------------------------------------------------------------------");
        
    }

    private static void cariData() throws IOException {

        //MEMBACA DATABASE ADA ATAU TIDAK
        try {
            File file = new File("database.txt");
        } catch (Exception e) {
            System.err.println("Database tidak ditemukan");
            System.err.println("Silahkan tambah data terlebih dahulu");
            tambahData();
            return;
        }        


        //AMBIL KEYWORD DARI USER
        Scanner user = new Scanner(System.in);
        System.out.print("Masukkan kata kunci untuk mencari buku : ");
        String cariString = user.nextLine();
        System.out.println();
        String[] keywords = cariString.split("\\s+");

        //CEK KEYWORD DI DATABASE
        cekBukuDatabase(keywords,true);
    }
    
    private static boolean cekBukuDatabase(String[] keywords, boolean isDisplay) throws IOException {

        FileReader fileInput = new FileReader("database.txt");
        BufferedReader bufferInput = new BufferedReader(fileInput);

        String data = bufferInput.readLine();
        int nomorData = 0;
        boolean isExist = false;

        if (isDisplay) {
            System.out.println("---------------------------------------------------------------------------------------------");
            System.out.println("| No |\tTahun |\tPenulis               |\tPenerbit              |\tJudul Buku            |");
            System.out.println("---------------------------------------------------------------------------------------------");
        }

        while(data != null) {
            
            //CEK KEYWORDS DIDALAM BARIS
            isExist = true;
            for (String keyword:keywords) {
                isExist = isExist && data.toLowerCase().contains(keyword.toLowerCase());
            }

            //JIKA KEYWORDS COCOK, MAKA TAMPILKAN
            if(isExist) {
                if(isDisplay) {
                nomorData++;
                StringTokenizer stringtoken = new StringTokenizer(data,",");

                stringtoken.nextToken();
                System.out.printf("| %2d ", nomorData);
                System.out.printf("|\t%4s  ",stringtoken.nextToken());
                System.out.printf("|\t%-20s  ",stringtoken.nextToken());
                System.out.printf("|\t%-20s  ",stringtoken.nextToken());
                System.out.printf("|\t%-20s  |",stringtoken.nextToken());
                System.out.print("\n");
            } else {
                break;
            }
            }

            data = bufferInput.readLine();
        }

        if (isDisplay) {
        System.out.println("---------------------------------------------------------------------------------------------");
        }

        return isExist;
    }

    private static void tambahData() throws IOException {

        FileWriter fileOutput = new FileWriter("database.txt",true);
        BufferedWriter bufferOutput = new BufferedWriter(fileOutput);

        Scanner user = new Scanner(System.in);
        String penulis, judul, penerbit, tahun;

        System.out.print("Input Nama Penulis    : ");
        penulis = user.nextLine();
        System.out.print("Input Judul Buku      : ");
        judul = user.nextLine();
        System.out.print("Input Nama Penerbit   : ");
        penerbit = user.nextLine();
        System.out.print("Input Tahun Terbit    : ");
        tahun = ambilTahun();

        String[] keywords = {tahun+","+penulis+","+penerbit+","+judul};
        System.out.println(Arrays.toString(keywords));

        boolean isExist = cekBukuDatabase(keywords, false);
        
        //MENULIS BUKU DI DATABASE
        if (!isExist) {
            //long nomorEntry = 1;
            long nomorEntry = ambilEntryPerTahun(penulis, tahun) + 1;

            String penulisTanpaSpasi = penulis.replaceAll("\\s+","");
            String primaryKey = penulisTanpaSpasi+"_"+tahun+"_"+nomorEntry;

            System.out.println("\nData yang akan anda masukan adalah : ");
            System.out.println("------------------------------------------------");
            System.out.println("Primary Key     : " + primaryKey);
            System.out.println("Tahun Terbit    : " + tahun);
            System.out.println("Penulis         : " + penulis);
            System.out.println("Judul           : " + judul);
            System.out.println("Penerbit        : " + penerbit);

            boolean isTambah = getYesNo("Apakah anda ingin menambah data tersebut ?");

            if (isTambah) {
                bufferOutput.write(primaryKey+","+tahun+","+penulis+","+penerbit+","+judul);
                bufferOutput.newLine();
                bufferOutput.flush();
            }

        } else {
            System.out.println("Buku yang dimasukan sudah tersedia");
            cekBukuDatabase(keywords, true);
        }

        bufferOutput.close();
    }

    private static String ambilTahun() throws IOException {
        boolean tahunValid = false;
        Scanner user = new Scanner(System.in);
        String tahunInput = user.nextLine();

        while (!tahunValid) {
            try {
                Year.parse(tahunInput);
                tahunValid = true;
            } catch (Exception e) {
                System.err.println("Input Tahun tidak valid");
                System.out.print("Input Tahun lagi    : ");
                tahunValid = false;
                tahunInput = user.nextLine();
            }
        }

        return tahunInput;
    }

    private static long ambilEntryPerTahun(String penulis, String tahun) throws IOException {
        FileReader fileInput = new FileReader("database.txt");
        BufferedReader bufferInput = new BufferedReader(fileInput);
        
        long entry = 0;
        String data = bufferInput.readLine();
        Scanner dataScanner;
        String primaryKey;

        while (data != null) {
            dataScanner = new Scanner(data);
            dataScanner.useDelimiter(",");
            primaryKey = dataScanner.next();
            
            dataScanner = new Scanner(primaryKey);
            dataScanner.useDelimiter("_");

            penulis = penulis.replaceAll("\\s" , "");

            if (penulis.equalsIgnoreCase(dataScanner.next()) && tahun.equalsIgnoreCase(dataScanner.next())) {
                entry = dataScanner.nextInt();
            }

            data = bufferInput.readLine();
        }
        return entry;
    }

    private static void deleteData() throws IOException {
        //KITA AMBIL DATABASE ASLI
        File database = new File("database.txt");
        FileReader fileInput = new FileReader(database);
        BufferedReader bufferedInput = new BufferedReader(fileInput);


        //BUAT DATABASE SEMENTARA
        File tempDB = new File("tempDB.txt");
        FileWriter fileOutput = new FileWriter(tempDB);
        BufferedWriter bufferedOutput = new BufferedWriter(fileOutput);


        //TAMPILKAN DATA
        System.out.println("List Buku");
        tampilkanData();

        //AMBIL USER INPUT UNTUK DELETE DATA
        Scanner user = new Scanner(System.in);
        System.out.print("\nMasukkan nomor buku yang ingin dihapus : ");
        int deleteNum = user.nextInt();

        //LOOPING UNTUK BACA DATA TIAP BARIS & SKIP DATA YANG DI DELETE
        int entryCounts = 0;

        String data = bufferedInput.readLine();
        
        boolean isFound = false;

        while (data != null) {
            entryCounts++;
            boolean isDelete = false;

            StringTokenizer Token = new StringTokenizer(data,",");
            
            //TAMPILKAN DATA YANG INGIN DI HAPUS
            if (deleteNum == entryCounts) {
                System.out.println("\nData yang ingin anda hapus adalah : ");
                System.out.println("--------------------------------------------");
                System.out.println("Referensi   : " + Token.nextToken());
                System.out.println("Tahun       : " + Token.nextToken());
                System.out.println("Penulis     : " + Token.nextToken());
                System.out.println("Penerbit    : " + Token.nextToken());
                System.out.println("Judul       : " + Token.nextToken());

                isDelete = getYesNo("Apakah anda yakin ingin menghapus ?");
                isFound = true;
            }

            if (isDelete) {
                //DATA TIDAK DIPINDAH KE tempDB
                System.out.println("Data berhasil dihapus");
            } else {
                //DATA DIPINDAH KE tempDB
                bufferedOutput.write(data);
                bufferedOutput.newLine();
            }
            data = bufferedInput.readLine();
        }

        if (!isFound) {
            System.err.println("Buku tidak ditemukan !");
        }

        //REFRESH BUFFER UNTUK MENULIS DATA
        bufferedOutput.flush();
        bufferedOutput.close();
        bufferedInput.close();
        fileOutput.close();
        fileInput.close();
        System.gc();

        //DELETE DATABASE ASLI
        database.delete();
        //RENAME tempDB MENJADI database
        tempDB.renameTo(database);

    }

    private static void updateData() throws IOException {
        //AMBIL DATABASE ORIGINAL
        File database = new File("database.txt");
        FileReader fileInput = new FileReader(database);
        BufferedReader bufferedInput = new BufferedReader(fileInput);
        
        //BUAT DATABASE SEMENTARA
        File tempDB = new File("tempDB.txt");
        FileWriter fileOutput = new FileWriter(tempDB);
        BufferedWriter bufferedOutput = new BufferedWriter(fileOutput);

        //TAMPILKAN DATA
        System.out.println("List Buku");
        tampilkanData();

        //AMBIL USER INPUT / PILIHAN DATA
        Scanner user = new Scanner(System.in);
        System.out.print("\nMasukkan nomor buku yang ingin diupdate : ");
        int updateNum = user.nextInt();
        
        //TAMPILKAN DATA YANG INGIN DIUPDATE
        String data = bufferedInput.readLine();
        int entryCounts = 0;

        while (data != null) {
            entryCounts++;

            StringTokenizer Token = new StringTokenizer(data,",");

            //tampilkan entryCounts == updateNum
            if (updateNum == entryCounts) {
                System.out.println("Data yang ingin anda Update adalah : ");
                System.out.println("--------------------------------------------");
                System.out.println("Referensi   : " + Token.nextToken());
                System.out.println("Tahun       : " + Token.nextToken());
                System.out.println("Penulis     : " + Token.nextToken());
                System.out.println("Penerbit    : " + Token.nextToken());
                System.out.println("Judul       : " + Token.nextToken());
            
                //update data


                //ambil input dari user
                String[] fieldData = {"Tahun","Penulis","Penerbit","Judul"};
                String[] tempData = new String[4];
                
                //refresh token
                Token = new StringTokenizer(data,",");
                String originalData = Token.nextToken(); 

                for (int i=0; i<fieldData.length; i++) {
                    boolean isUpdate = getYesNo("Apakah anda ingin mengubah " + fieldData[i] + " ? ");
                    originalData = Token.nextToken();

                    if (isUpdate) {
                        //inputan user
                        user = new Scanner(System.in);
                        System.out.print("\nMasukkan " + fieldData[i] + " yang baru : ");
                        tempData[i] = user.nextLine();
                    } else {
                        tempData[i] = originalData;
                    }
                }

                //tampilkan data baru
                Token = new StringTokenizer(data,",");
                Token.nextToken();

                System.out.println("\nData setelah diupdate : ");
                System.out.println("--------------------------------------------");
                System.out.println("Tahun       : " + Token.nextToken() + " --> " + tempData[0]);
                System.out.println("Penulis     : " + Token.nextToken() + " --> " + tempData[1]);
                System.out.println("Penerbit    : " + Token.nextToken() + " --> " + tempData[2]);
                System.out.println("Judul       : " + Token.nextToken() + " --> " + tempData[3]);
                System.out.println();
                System.out.println(Arrays.toString(tempData));

                boolean isUpdate = getYesNo("Apakah anda yakin ingin mengupdate data tersebut ? ");

                if (isUpdate) {
                    //cek data baru di database
                    boolean isExist = cekBukuDatabase(tempData, false);

                    if (isExist) {
                        System.err.println("Data buku sudah ada di database, Proses dibatalkan");
                        bufferedOutput.write(data);
                    } else {
                        //Format data baru kedalam database
                        String tahun = tempData[0];
                        String penulis = tempData[1];
                        String penerbit = tempData[2];
                        String judul = tempData[3];

                        //kita buat primary key 
                        long nomorEntry = ambilEntryPerTahun(penulis, tahun) + 1;

                        String penulisTanpaSpasi = penulis.replaceAll("\\s+","");
                        String primaryKey = penulisTanpaSpasi+"_"+tahun+"_"+nomorEntry;

                        //tulis data ke database
                        bufferedOutput.write(primaryKey+","+tahun+","+penulis+","+penerbit+","+judul);
                    }
                    
                } else {
                    //copy data
                    bufferedOutput.write(data);
                }

            } else {
                //copy data
                bufferedOutput.write(data);
            }
            bufferedOutput.newLine();
            data = bufferedInput.readLine();
        }

        //menulis data ke file
        bufferedOutput.flush();
        bufferedOutput.close();
        bufferedInput.close();
        fileOutput.close();
        fileInput.close();
        System.gc();

        //delete database asli
        database.delete();

        //rename file tempDB menjadi database.txt
        tempDB.renameTo(database);

    }

    private static boolean getYesNo(String message) {
        Scanner user = new Scanner(System.in);

        System.out.print("\n" + message + " [ya/tidak] = ");
        String pilih = user.next();
        
        while (!pilih.equalsIgnoreCase("ya") && (!pilih.equalsIgnoreCase("tidak"))) {
            System.err.println("Inputan anda tidak sesuai !\nMohon input sesuai ketentuan");
            System.out.print("\n" + message + " [ya/tidak] = ");
            pilih = user.next();
        }

        return pilih.equalsIgnoreCase("ya");
        
    }
    
    
}



// private static void tampilkanData() throws IOException {

//         FileReader fileInput;
//         BufferedReader bufferInput;

//         try {
//             fileInput = new FileReader("database.txt");
//             bufferInput = new BufferedReader(fileInput);
//         } catch (Exception e) {
//             System.err.println("Database tidak ditemukan");
//             System.err.println("Silahkan tambah data terlebih dahulu");
//             return;
//         }

        
//         System.out.println("--------------------------------------------------------------------------");
//         System.out.println("| No |\tTahun |\tPenulis         |\tPenerbit     |\tJudul Buku   |");
//         System.out.println("--------------------------------------------------------------------------");
        
//         String data = bufferInput.readLine();
//         int nomorData = 0;

//         while(data != null) {

//             nomorData++;

//             StringTokenizer stringtoken = new StringTokenizer(data,",");

//             stringtoken.nextToken();
//             System.out.printf("| %2d ", nomorData);
//             System.out.printf("|\t%4s  ",stringtoken.nextToken());
//             System.out.printf("|\t%s  ",stringtoken.nextToken());
//             System.out.printf("|\t%s  ",stringtoken.nextToken());
//             System.out.printf("|\t%s  |",stringtoken.nextToken());
//             System.out.print("\n");

//             data = bufferInput.readLine();
//         }

        
//     }


/* private static void clearScreen() {
     try {
         if (System.getProperty("os name").contains("windows")) {
             new ProcessBuilder("cmd","/c","cls").inheritIO().start().waitFor();
         } else {
             System.out.println("\033\143");
         }
     } catch (Exception exception) {
         System.err.println("tidak bisa clearscreen");
     }
 }*/