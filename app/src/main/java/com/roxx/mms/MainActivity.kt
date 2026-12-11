findViewById<Button>(R.id.btnUnlock).setOnClickListener {
    val intent = Intent(this, PaymentActivity::class.java)
    startActivity(intent)
}
