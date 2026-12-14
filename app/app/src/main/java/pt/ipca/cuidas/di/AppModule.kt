// Injeção de dependências com Hilt: aqui diz-se como criar cada objeto partilhado da app.
// Cada objeto é @Singleton (criado uma só vez) e o Hilt entrega-o aos ViewModels pelo construtor (@Inject).
package pt.ipca.cuidas.di

import android.app.Application
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import pt.ipca.cuidas.data.local.CuidasBd
import pt.ipca.cuidas.data.local.Preferencias
import pt.ipca.cuidas.data.local.criarCuidasBd
import pt.ipca.cuidas.data.remote.AutenticacaoRepositorio
import pt.ipca.cuidas.data.remote.Rede
import pt.ipca.cuidas.data.repository.ContactoRepositorio
import pt.ipca.cuidas.data.repository.ConteudoRepositorio
import pt.ipca.cuidas.data.repository.DadosUtilizadorRepositorio
import pt.ipca.cuidas.data.repository.MedicamentoRepositorio
import pt.ipca.cuidas.data.repository.RegistoDiasRepositorio
import pt.ipca.cuidas.data.repository.TomaRepositorio
import pt.ipca.cuidas.lembretes.AgendadorLembretes
import pt.ipca.cuidas.utils.Voz

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // Definições do utilizador guardadas no telemóvel (tamanho da letra, leitura em voz alta, boas vindas feitas, ...).
    @Provides
    @Singleton
    fun providePreferencias(app: Application): Preferencias = Preferencias(app)

    // Base de dados Room da app (medicamentos, tomas, contactos e conteúdos).
    @Provides
    @Singleton
    fun provideCuidasBd(app: Application): CuidasBd = criarCuidasBd(app)

    // Conteúdos aprovados pela ULSBE (artigos, perguntas, dicionário, percursos e sinais).
    @Provides
    @Singleton
    fun provideConteudoRepositorio(app: Application, bd: CuidasBd): ConteudoRepositorio = ConteudoRepositorio(app, bd)

    // Medicamentos e horários.
    @Provides
    @Singleton
    fun provideMedicamentoRepositorio(bd: CuidasBd): MedicamentoRepositorio = MedicamentoRepositorio(bd)

    // Tomas confirmadas; usa os medicamentos para saber o que estava previsto.
    @Provides
    @Singleton
    fun provideTomaRepositorio(bd: CuidasBd, medicamentos: MedicamentoRepositorio): TomaRepositorio =
        TomaRepositorio(bd, medicamentos)

    // Resumo de cada dia para o histórico e o início.
    @Provides
    @Singleton
    fun provideRegistoDiasRepositorio(medicamentos: MedicamentoRepositorio, tomas: TomaRepositorio): RegistoDiasRepositorio =
        RegistoDiasRepositorio(medicamentos, tomas)

    // Contactos importantes (SNS 24, 112, médico, farmácia, ...).
    @Provides
    @Singleton
    fun provideContactoRepositorio(bd: CuidasBd): ContactoRepositorio = ContactoRepositorio(bd)

    // Apagar os dados pessoais (RF03).
    @Provides
    @Singleton
    fun provideDadosUtilizadorRepositorio(app: Application, bd: CuidasBd): DadosUtilizadorRepositorio =
        DadosUtilizadorRepositorio(app, bd)

    // Leitura em voz alta (botão "Ouvir").
    @Provides
    @Singleton
    fun provideVoz(app: Application): Voz = Voz(app)

    // Alarmes dos lembretes de cada toma.
    @Provides
    @Singleton
    fun provideAgendadorLembretes(
        app: Application,
        medicamentos: MedicamentoRepositorio,
        preferencias: Preferencias,
    ): AgendadorLembretes = AgendadorLembretes(app, medicamentos, preferencias)

    // Login com a conta Google (Firebase Auth).
    @Provides
    @Singleton
    fun provideAutenticacaoRepositorio(): AutenticacaoRepositorio = AutenticacaoRepositorio()

    // Estado da internet, para o ecrã Entrar.
    @Provides
    @Singleton
    fun provideRede(app: Application): Rede = Rede(app)
}
