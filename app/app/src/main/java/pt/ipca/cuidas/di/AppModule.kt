// Injeção de dependências com Dagger Hilt (substitui o antigo object Contentor).
// @Module: diz ao Hilt COMO criar os objetos da app (base de dados, preferências, repositórios, ...).
// @InstallIn(SingletonComponent::class) + @Singleton: cada objeto é criado uma só vez e dura enquanto a app estiver aberta.
// Os ViewModels recebem estes objetos no construtor (@HiltViewModel + @Inject), por isso nunca os criam nem
// chamam o Room diretamente: falam só com os repositórios.
package pt.ipca.cuidas.di

import android.app.Application
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import pt.ipca.cuidas.data.local.CuidasBd
import pt.ipca.cuidas.data.local.Preferencias
import pt.ipca.cuidas.data.remote.AutenticacaoRepositorio
import pt.ipca.cuidas.data.remote.Rede
import pt.ipca.cuidas.data.local.criarCuidasBd
import pt.ipca.cuidas.data.repository.CompreensaoRepositorio
import pt.ipca.cuidas.data.repository.ContactoRepositorio
import pt.ipca.cuidas.data.repository.ConteudoRepositorio
import pt.ipca.cuidas.data.repository.DadosUtilizadorRepositorio
import pt.ipca.cuidas.data.repository.IndicadoresRepositorio
import pt.ipca.cuidas.data.repository.MedicamentoRepositorio
import pt.ipca.cuidas.data.repository.RegistoDiasRepositorio
import pt.ipca.cuidas.data.repository.SessaoBackoffice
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

    // Base de dados Room: uma só instância para a app inteira (padrão Singleton).
    @Provides
    @Singleton
    fun provideCuidasBd(app: Application): CuidasBd = criarCuidasBd(app)

    // Conteúdos aprovados (artigos, perguntas, dicionário, percursos e sinais): guardados no telemóvel.
    @Provides
    @Singleton
    fun provideConteudoRepositorio(app: Application, bd: CuidasBd): ConteudoRepositorio =
        ConteudoRepositorio(app, bd)

    // Guarda os eventos anónimos e calcula os indicadores da área profissional.
    @Provides
    @Singleton
    fun provideIndicadoresRepositorio(bd: CuidasBd): IndicadoresRepositorio = IndicadoresRepositorio(bd)

    // Medicamentos e os seus horários (listar, guardar, apagar).
    @Provides
    @Singleton
    fun provideMedicamentoRepositorio(bd: CuidasBd): MedicamentoRepositorio = MedicamentoRepositorio(bd)

    // Registo das tomas (tomada, falhada, ...); usa os medicamentos para saber o que estava previsto.
    @Provides
    @Singleton
    fun provideTomaRepositorio(bd: CuidasBd, medicamentos: MedicamentoRepositorio): TomaRepositorio =
        TomaRepositorio(bd, medicamentos)

    // Resumo de cada dia (tomas feitas e previstas) para o histórico e o início.
    @Provides
    @Singleton
    fun provideRegistoDiasRepositorio(medicamentos: MedicamentoRepositorio, tomas: TomaRepositorio): RegistoDiasRepositorio =
        RegistoDiasRepositorio(medicamentos, tomas)

    // Contactos importantes (SNS 24, 112, médico, farmácia, ...).
    @Provides
    @Singleton
    fun provideContactoRepositorio(bd: CuidasBd): ContactoRepositorio = ContactoRepositorio(bd)

    // Respostas às perguntas de compreensão e temas "ainda não percebi".
    @Provides
    @Singleton
    fun provideCompreensaoRepositorio(bd: CuidasBd): CompreensaoRepositorio = CompreensaoRepositorio(bd)

    // Apagar todos os dados pessoais (Definições).
    @Provides
    @Singleton
    fun provideDadosUtilizadorRepositorio(app: Application, bd: CuidasBd): DadosUtilizadorRepositorio =
        DadosUtilizadorRepositorio(app, bd)

    // Leitura em voz alta dos textos dos ecrãs (botão "Ouvir").
    @Provides
    @Singleton
    fun provideVoz(app: Application): Voz = Voz(app)

    // Sessão do profissional na área profissional (backoffice) dentro da app.
    @Provides
    @Singleton
    fun provideSessaoBackoffice(
        bd: CuidasBd,
        conteudos: ConteudoRepositorio,
        indicadores: IndicadoresRepositorio,
    ): SessaoBackoffice = SessaoBackoffice(bd, conteudos, indicadores)

    // Marca e desmarca os alarmes dos lembretes de cada toma.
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
