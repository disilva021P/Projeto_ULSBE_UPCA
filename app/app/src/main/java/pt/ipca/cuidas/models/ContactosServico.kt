// Números do SNS 24 e do 112 lidos do SQLite, para os ecrãs de alerta e do dia a dia.
package pt.ipca.cuidas.models

data class ContactosServico(val sns24: Contacto? = null, val emergencia: Contacto? = null)
 
