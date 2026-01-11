package ui

import dao.PemesananDAO
import model.Pemesanan
import javax.swing.*
import javax.swing.table.DefaultTableModel

class MainFrame : JFrame() {

    private val txtNama = JTextField()
    private val cbFilm = JComboBox(arrayOf("Avengers", "Avatar", "Batman"))
    private val cbJam = JComboBox(arrayOf("10:00", "13:00", "16:00"))
    private val txtKursi = JTextField()

    private val model = DefaultTableModel(
        arrayOf("ID", "Nama", "Film", "Jam", "Kursi"), 0
    )
    private val table = JTable(model)

    private var selectedId = 0

    private var kursiDipilih = ""
    private val tombolKursi = mutableMapOf<String, JButton>()
    private val txtSearch = JTextField()


    init {
        title = "Pemesanan Tiket Bioskop"
        setSize(800, 500)
        layout = null
        defaultCloseOperation = EXIT_ON_CLOSE

        addLabel("Nama", 30, 30)
        txtNama.setBounds(120, 30, 200, 25)
        add(txtNama)

        addLabel("Film", 30, 70)
        cbFilm.setBounds(120, 70, 200, 25)
        add(cbFilm)

        addLabel("Jam", 30, 110)
        cbJam.setBounds(120, 110, 200, 25)
        add(cbJam)

        addLabel("Kursi", 30, 150)
        txtKursi.setBounds(120, 150, 200, 25)
        add(txtKursi)

        addLabel("Cari", 350, 340)
        txtSearch.setBounds(400, 340, 200, 25)
        add(txtSearch)


        val btnTambah = JButton("Tambah")
        btnTambah.setBounds(30, 200, 90, 30)
        btnTambah.addActionListener { tambah() }
        add(btnTambah)

        val btnUbah = JButton("Ubah")
        btnUbah.setBounds(130, 200, 90, 30)
        btnUbah.addActionListener { ubah() }
        add(btnUbah)

        val btnHapus = JButton("Hapus")
        btnHapus.setBounds(230, 200, 90, 30)
        btnHapus.addActionListener { hapus() }
        add(btnHapus)

        val scroll = JScrollPane(table)
        scroll.setBounds(350, 30, 420, 300)
        add(scroll)

        val panelKursi = JPanel()
        panelKursi.layout = java.awt.GridLayout(4, 5, 5, 5)
        panelKursi.border = BorderFactory.createTitledBorder("Pilih Kursi")
        panelKursi.setBounds(30, 260, 290, 160)

        val btnCetak = JButton("Cetak Tiket")
        btnCetak.setBounds(30, 420, 290, 30)
        btnCetak.addActionListener { cetakTiket() }
        add(btnCetak)

        val baris = arrayOf("A", "B", "C", "D")
        val kursiTerpesan = PemesananDAO().getKursiTerpesan()

        for (b in baris) {
            for (i in 1..5) {
                val kode = "$b$i"
                val btn = JButton(kode)

                if (kursiTerpesan.contains(kode)) {
                    btn.isEnabled = false
                }

                btn.addActionListener {
                    kursiDipilih = kode
                    txtKursi.text = kode
                }

                tombolKursi[kode] = btn
                panelKursi.add(btn)
            }
        }

        add(panelKursi)

        txtSearch.addKeyListener(object : java.awt.event.KeyAdapter() {
            override fun keyReleased(e: java.awt.event.KeyEvent) {
                val keyword = txtSearch.text

                if (keyword.isEmpty()) {
                    loadTable()
                } else {
                    loadTableSearch(keyword)
                }
            }
        })



        table.selectionModel.addListSelectionListener {
            val row = table.selectedRow
            if (row >= 0) {
                selectedId = model.getValueAt(row, 0).toString().toInt()
                txtNama.text = model.getValueAt(row, 1).toString()
                cbFilm.selectedItem = model.getValueAt(row, 2)
                cbJam.selectedItem = model.getValueAt(row, 3)
                txtKursi.text = model.getValueAt(row, 4).toString()
            }
        }

        loadTable()
    }

    private fun addLabel(text: String, x: Int, y: Int) {
        val lbl = JLabel(text)
        lbl.setBounds(x, y, 80, 25)
        add(lbl)
    }

    private fun loadTable() {
        model.setRowCount(0)
        for (p in PemesananDAO().getAll()) {
            model.addRow(arrayOf(p.id, p.nama, p.film, p.jam, p.kursi))
        }
    }

    private fun tambah() {
        if (kursiDipilih.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Silakan pilih kursi!")
            return
        }

        PemesananDAO().insert(
            Pemesanan(
                nama = txtNama.text,
                film = cbFilm.selectedItem.toString(),
                jam = cbJam.selectedItem.toString(),
                kursi = kursiDipilih
            )
        )

        tombolKursi[kursiDipilih]?.isEnabled = false
        kursiDipilih = ""
        txtKursi.text = ""

        loadTable()
    }

    private fun loadTableSearch(keyword: String) {
        model.setRowCount(0)

        val data = PemesananDAO().search(keyword)
        for (p in data) {
            model.addRow(arrayOf(p.id, p.nama, p.film, p.jam, p.kursi))
        }
    }

    private fun ubah() {
        PemesananDAO().update(
            Pemesanan(
                id = selectedId,
                nama = txtNama.text,
                film = cbFilm.selectedItem.toString(),
                jam = cbJam.selectedItem.toString(),
                kursi = txtKursi.text
            )
        )
        loadTable()
    }

    private fun hapus() {
        PemesananDAO().delete(selectedId)
        loadTable()
    }

    private fun cetakTiket() {
        val row = table.selectedRow
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel terlebih dahulu!")
            return
        }

        val tiket = """
        ===== TIKET BIOSKOP =====
        Nama   : ${model.getValueAt(row, 1)}
        Film   : ${model.getValueAt(row, 2)}
        Jam    : ${model.getValueAt(row, 3)}
        Kursi  : ${model.getValueAt(row, 4)}
        ========================
        Tunjukkan tiket ini saat masuk studio
    """.trimIndent()

        JOptionPane.showMessageDialog(
            this,
            tiket,
            "Tiket Digital",
            JOptionPane.INFORMATION_MESSAGE
        )
        // Sembunyikan kolom ID (kolom ke-0)
        table.columnModel.getColumn(0).minWidth = 0
        table.columnModel.getColumn(0).maxWidth = 0
        table.columnModel.getColumn(0).width = 0
        table.print()
    }




}
