// Generated from us255.g4 by ANTLR 4.13.1

package com.shodrone.DSL.proposal.us255;

import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.atn.ATN;
import org.antlr.v4.runtime.atn.ATNDeserializer;
import org.antlr.v4.runtime.atn.ParserATNSimulator;
import org.antlr.v4.runtime.atn.PredictionContextCache;
import org.antlr.v4.runtime.dfa.DFA;
import org.antlr.v4.runtime.tree.ParseTreeListener;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.List;

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast", "CheckReturnValue"})
public class us255Parser extends Parser {
	static { RuntimeMetaData.checkVersion("4.13.1", RuntimeMetaData.VERSION); }

	protected static final DFA[] _decisionToDFA;
	protected static final PredictionContextCache _sharedContextCache =
		new PredictionContextCache();
	public static final int
		WS=1, COMPANY_NAME=2, COMPANY_NAME_BRACKET=3, ADDRESS_PLACEHOLDER=4, VAT_PLACEHOLDER=5, 
		PROPOSAL_NUMBER=6, SHOW_PROPOSAL_NUMBER=7, DATE_PLACEHOLDER=8, LINK_PLACEHOLDER=9, 
		INSURANCE_PLACEHOLDER=10, CRM_MANAGER_NAME=11, CUSTOMER_REP_NAME=12, GPS_COORDINATES=13, 
		TIME_PLACEHOLDER=14, DURATION_PLACEHOLDER=15, MODEL_PLACEHOLDER=16, QUANTITY_PLACEHOLDER=17, 
		POSITION_PLACEHOLDER=18, FIGURE_NAME_PLACEHOLDER=19, PAGE_BREAK=20, LIST_HEADER=21, 
		LIST_ITEM=22, TEXT=23;
	public static final int
		RULE_document = 0, RULE_text = 1, RULE_placeholder = 2, RULE_companyPlaceholder = 3, 
		RULE_addressPlaceholder = 4, RULE_vatPlaceholder = 5, RULE_proposalPlaceholder = 6, 
		RULE_datePlaceholder = 7, RULE_linkPlaceholder = 8, RULE_insurancePlaceholder = 9, 
		RULE_namePlaceholder = 10, RULE_locationPlaceholder = 11, RULE_timePlaceholder = 12, 
		RULE_durationPlaceholder = 13, RULE_modelPlaceholder = 14, RULE_quantityPlaceholder = 15, 
		RULE_positionPlaceholder = 16, RULE_figurePlaceholder = 17, RULE_heading = 18, 
		RULE_item = 19, RULE_content = 20, RULE_block = 21, RULE_pageBreak = 22;
	private static String[] makeRuleNames() {
		return new String[] {
			"document", "text", "placeholder", "companyPlaceholder", "addressPlaceholder", 
			"vatPlaceholder", "proposalPlaceholder", "datePlaceholder", "linkPlaceholder", 
			"insurancePlaceholder", "namePlaceholder", "locationPlaceholder", "timePlaceholder", 
			"durationPlaceholder", "modelPlaceholder", "quantityPlaceholder", "positionPlaceholder", 
			"figurePlaceholder", "heading", "item", "content", "block", "pageBreak"
		};
	}
	public static final String[] ruleNames = makeRuleNames();

	private static String[] makeLiteralNames() {
		return new String[] {
			null, null, "'[Company name]'", "'[Company Name]'", "'[Address with postal code and country]'", 
			"'[VAT Number]'", "'[proposal number]'", "'[show proposal number]'", 
			null, null, null, "'[CRM Manager Name]'", "'[Customer Representative Name]'", 
			"'[GPS coordinates of the location]'", "'[time of the event]'", "'[duration]'", 
			"'[model]'", "'[quantity]'", "'[position in show]'", "'[figure name]'", 
			"'[page break]'"
		};
	}
	private static final String[] _LITERAL_NAMES = makeLiteralNames();
	private static String[] makeSymbolicNames() {
		return new String[] {
			null, "WS", "COMPANY_NAME", "COMPANY_NAME_BRACKET", "ADDRESS_PLACEHOLDER", 
			"VAT_PLACEHOLDER", "PROPOSAL_NUMBER", "SHOW_PROPOSAL_NUMBER", "DATE_PLACEHOLDER", 
			"LINK_PLACEHOLDER", "INSURANCE_PLACEHOLDER", "CRM_MANAGER_NAME", "CUSTOMER_REP_NAME", 
			"GPS_COORDINATES", "TIME_PLACEHOLDER", "DURATION_PLACEHOLDER", "MODEL_PLACEHOLDER", 
			"QUANTITY_PLACEHOLDER", "POSITION_PLACEHOLDER", "FIGURE_NAME_PLACEHOLDER", 
			"PAGE_BREAK", "LIST_HEADER", "LIST_ITEM", "TEXT"
		};
	}
	private static final String[] _SYMBOLIC_NAMES = makeSymbolicNames();
	public static final Vocabulary VOCABULARY = new VocabularyImpl(_LITERAL_NAMES, _SYMBOLIC_NAMES);

	/**
	 * @deprecated Use {@link #VOCABULARY} instead.
	 */
	@Deprecated
	public static final String[] tokenNames;
	static {
		tokenNames = new String[_SYMBOLIC_NAMES.length];
		for (int i = 0; i < tokenNames.length; i++) {
			tokenNames[i] = VOCABULARY.getLiteralName(i);
			if (tokenNames[i] == null) {
				tokenNames[i] = VOCABULARY.getSymbolicName(i);
			}

			if (tokenNames[i] == null) {
				tokenNames[i] = "<INVALID>";
			}
		}
	}

	@Override
	@Deprecated
	public String[] getTokenNames() {
		return tokenNames;
	}

	@Override

	public Vocabulary getVocabulary() {
		return VOCABULARY;
	}

	@Override
	public String getGrammarFileName() { return "us255.g4"; }

	@Override
	public String[] getRuleNames() { return ruleNames; }

	@Override
	public String getSerializedATN() { return _serializedATN; }

	@Override
	public ATN getATN() { return _ATN; }

	public us255Parser(TokenStream input) {
		super(input);
		_interp = new ParserATNSimulator(this,_ATN,_decisionToDFA,_sharedContextCache);
	}

	@SuppressWarnings("CheckReturnValue")
	public static class DocumentContext extends ParserRuleContext {
		public TerminalNode EOF() { return getToken(us255Parser.EOF, 0); }
		public List<BlockContext> block() {
			return getRuleContexts(BlockContext.class);
		}
		public BlockContext block(int i) {
			return getRuleContext(BlockContext.class,i);
		}
		public DocumentContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_document; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterDocument(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitDocument(this);
		}
	}

	public final DocumentContext document() throws RecognitionException {
		DocumentContext _localctx = new DocumentContext(_ctx, getState());
		enterRule(_localctx, 0, RULE_document);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(47); 
			_errHandler.sync(this);
			_la = _input.LA(1);
			do {
				{
				{
				setState(46);
				block();
				}
				}
				setState(49); 
				_errHandler.sync(this);
				_la = _input.LA(1);
			} while ( (((_la) & ~0x3f) == 0 && ((1L << _la) & 15728636L) != 0) );
			setState(51);
			match(EOF);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class TextContext extends ParserRuleContext {
		public TerminalNode TEXT() { return getToken(us255Parser.TEXT, 0); }
		public TextContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_text; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterText(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitText(this);
		}
	}

	public final TextContext text() throws RecognitionException {
		TextContext _localctx = new TextContext(_ctx, getState());
		enterRule(_localctx, 2, RULE_text);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(53);
			match(TEXT);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class PlaceholderContext extends ParserRuleContext {
		public CompanyPlaceholderContext companyPlaceholder() {
			return getRuleContext(CompanyPlaceholderContext.class,0);
		}
		public AddressPlaceholderContext addressPlaceholder() {
			return getRuleContext(AddressPlaceholderContext.class,0);
		}
		public VatPlaceholderContext vatPlaceholder() {
			return getRuleContext(VatPlaceholderContext.class,0);
		}
		public ProposalPlaceholderContext proposalPlaceholder() {
			return getRuleContext(ProposalPlaceholderContext.class,0);
		}
		public DatePlaceholderContext datePlaceholder() {
			return getRuleContext(DatePlaceholderContext.class,0);
		}
		public LinkPlaceholderContext linkPlaceholder() {
			return getRuleContext(LinkPlaceholderContext.class,0);
		}
		public InsurancePlaceholderContext insurancePlaceholder() {
			return getRuleContext(InsurancePlaceholderContext.class,0);
		}
		public NamePlaceholderContext namePlaceholder() {
			return getRuleContext(NamePlaceholderContext.class,0);
		}
		public LocationPlaceholderContext locationPlaceholder() {
			return getRuleContext(LocationPlaceholderContext.class,0);
		}
		public TimePlaceholderContext timePlaceholder() {
			return getRuleContext(TimePlaceholderContext.class,0);
		}
		public DurationPlaceholderContext durationPlaceholder() {
			return getRuleContext(DurationPlaceholderContext.class,0);
		}
		public ModelPlaceholderContext modelPlaceholder() {
			return getRuleContext(ModelPlaceholderContext.class,0);
		}
		public QuantityPlaceholderContext quantityPlaceholder() {
			return getRuleContext(QuantityPlaceholderContext.class,0);
		}
		public PositionPlaceholderContext positionPlaceholder() {
			return getRuleContext(PositionPlaceholderContext.class,0);
		}
		public FigurePlaceholderContext figurePlaceholder() {
			return getRuleContext(FigurePlaceholderContext.class,0);
		}
		public PlaceholderContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_placeholder; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterPlaceholder(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitPlaceholder(this);
		}
	}

	public final PlaceholderContext placeholder() throws RecognitionException {
		PlaceholderContext _localctx = new PlaceholderContext(_ctx, getState());
		enterRule(_localctx, 4, RULE_placeholder);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(70);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case COMPANY_NAME:
			case COMPANY_NAME_BRACKET:
				{
				setState(55);
				companyPlaceholder();
				}
				break;
			case ADDRESS_PLACEHOLDER:
				{
				setState(56);
				addressPlaceholder();
				}
				break;
			case VAT_PLACEHOLDER:
				{
				setState(57);
				vatPlaceholder();
				}
				break;
			case PROPOSAL_NUMBER:
			case SHOW_PROPOSAL_NUMBER:
				{
				setState(58);
				proposalPlaceholder();
				}
				break;
			case DATE_PLACEHOLDER:
				{
				setState(59);
				datePlaceholder();
				}
				break;
			case LINK_PLACEHOLDER:
				{
				setState(60);
				linkPlaceholder();
				}
				break;
			case INSURANCE_PLACEHOLDER:
				{
				setState(61);
				insurancePlaceholder();
				}
				break;
			case CRM_MANAGER_NAME:
			case CUSTOMER_REP_NAME:
				{
				setState(62);
				namePlaceholder();
				}
				break;
			case GPS_COORDINATES:
				{
				setState(63);
				locationPlaceholder();
				}
				break;
			case TIME_PLACEHOLDER:
				{
				setState(64);
				timePlaceholder();
				}
				break;
			case DURATION_PLACEHOLDER:
				{
				setState(65);
				durationPlaceholder();
				}
				break;
			case MODEL_PLACEHOLDER:
				{
				setState(66);
				modelPlaceholder();
				}
				break;
			case QUANTITY_PLACEHOLDER:
				{
				setState(67);
				quantityPlaceholder();
				}
				break;
			case POSITION_PLACEHOLDER:
				{
				setState(68);
				positionPlaceholder();
				}
				break;
			case FIGURE_NAME_PLACEHOLDER:
				{
				setState(69);
				figurePlaceholder();
				}
				break;
			default:
				throw new NoViableAltException(this);
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class CompanyPlaceholderContext extends ParserRuleContext {
		public TerminalNode COMPANY_NAME() { return getToken(us255Parser.COMPANY_NAME, 0); }
		public TerminalNode COMPANY_NAME_BRACKET() { return getToken(us255Parser.COMPANY_NAME_BRACKET, 0); }
		public CompanyPlaceholderContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_companyPlaceholder; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterCompanyPlaceholder(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitCompanyPlaceholder(this);
		}
	}

	public final CompanyPlaceholderContext companyPlaceholder() throws RecognitionException {
		CompanyPlaceholderContext _localctx = new CompanyPlaceholderContext(_ctx, getState());
		enterRule(_localctx, 6, RULE_companyPlaceholder);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(72);
			_la = _input.LA(1);
			if ( !(_la==COMPANY_NAME || _la==COMPANY_NAME_BRACKET) ) {
			_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class AddressPlaceholderContext extends ParserRuleContext {
		public TerminalNode ADDRESS_PLACEHOLDER() { return getToken(us255Parser.ADDRESS_PLACEHOLDER, 0); }
		public AddressPlaceholderContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_addressPlaceholder; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterAddressPlaceholder(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitAddressPlaceholder(this);
		}
	}

	public final AddressPlaceholderContext addressPlaceholder() throws RecognitionException {
		AddressPlaceholderContext _localctx = new AddressPlaceholderContext(_ctx, getState());
		enterRule(_localctx, 8, RULE_addressPlaceholder);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(74);
			match(ADDRESS_PLACEHOLDER);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class VatPlaceholderContext extends ParserRuleContext {
		public TerminalNode VAT_PLACEHOLDER() { return getToken(us255Parser.VAT_PLACEHOLDER, 0); }
		public VatPlaceholderContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_vatPlaceholder; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterVatPlaceholder(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitVatPlaceholder(this);
		}
	}

	public final VatPlaceholderContext vatPlaceholder() throws RecognitionException {
		VatPlaceholderContext _localctx = new VatPlaceholderContext(_ctx, getState());
		enterRule(_localctx, 10, RULE_vatPlaceholder);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(76);
			match(VAT_PLACEHOLDER);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ProposalPlaceholderContext extends ParserRuleContext {
		public TerminalNode PROPOSAL_NUMBER() { return getToken(us255Parser.PROPOSAL_NUMBER, 0); }
		public TerminalNode SHOW_PROPOSAL_NUMBER() { return getToken(us255Parser.SHOW_PROPOSAL_NUMBER, 0); }
		public ProposalPlaceholderContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_proposalPlaceholder; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterProposalPlaceholder(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitProposalPlaceholder(this);
		}
	}

	public final ProposalPlaceholderContext proposalPlaceholder() throws RecognitionException {
		ProposalPlaceholderContext _localctx = new ProposalPlaceholderContext(_ctx, getState());
		enterRule(_localctx, 12, RULE_proposalPlaceholder);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(78);
			_la = _input.LA(1);
			if ( !(_la==PROPOSAL_NUMBER || _la==SHOW_PROPOSAL_NUMBER) ) {
			_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class DatePlaceholderContext extends ParserRuleContext {
		public TerminalNode DATE_PLACEHOLDER() { return getToken(us255Parser.DATE_PLACEHOLDER, 0); }
		public DatePlaceholderContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_datePlaceholder; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterDatePlaceholder(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitDatePlaceholder(this);
		}
	}

	public final DatePlaceholderContext datePlaceholder() throws RecognitionException {
		DatePlaceholderContext _localctx = new DatePlaceholderContext(_ctx, getState());
		enterRule(_localctx, 14, RULE_datePlaceholder);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(80);
			match(DATE_PLACEHOLDER);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class LinkPlaceholderContext extends ParserRuleContext {
		public TerminalNode LINK_PLACEHOLDER() { return getToken(us255Parser.LINK_PLACEHOLDER, 0); }
		public LinkPlaceholderContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_linkPlaceholder; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterLinkPlaceholder(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitLinkPlaceholder(this);
		}
	}

	public final LinkPlaceholderContext linkPlaceholder() throws RecognitionException {
		LinkPlaceholderContext _localctx = new LinkPlaceholderContext(_ctx, getState());
		enterRule(_localctx, 16, RULE_linkPlaceholder);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(82);
			match(LINK_PLACEHOLDER);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class InsurancePlaceholderContext extends ParserRuleContext {
		public TerminalNode INSURANCE_PLACEHOLDER() { return getToken(us255Parser.INSURANCE_PLACEHOLDER, 0); }
		public InsurancePlaceholderContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_insurancePlaceholder; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterInsurancePlaceholder(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitInsurancePlaceholder(this);
		}
	}

	public final InsurancePlaceholderContext insurancePlaceholder() throws RecognitionException {
		InsurancePlaceholderContext _localctx = new InsurancePlaceholderContext(_ctx, getState());
		enterRule(_localctx, 18, RULE_insurancePlaceholder);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(84);
			match(INSURANCE_PLACEHOLDER);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class NamePlaceholderContext extends ParserRuleContext {
		public TerminalNode CRM_MANAGER_NAME() { return getToken(us255Parser.CRM_MANAGER_NAME, 0); }
		public TerminalNode CUSTOMER_REP_NAME() { return getToken(us255Parser.CUSTOMER_REP_NAME, 0); }
		public NamePlaceholderContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_namePlaceholder; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterNamePlaceholder(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitNamePlaceholder(this);
		}
	}

	public final NamePlaceholderContext namePlaceholder() throws RecognitionException {
		NamePlaceholderContext _localctx = new NamePlaceholderContext(_ctx, getState());
		enterRule(_localctx, 20, RULE_namePlaceholder);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(86);
			_la = _input.LA(1);
			if ( !(_la==CRM_MANAGER_NAME || _la==CUSTOMER_REP_NAME) ) {
			_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class LocationPlaceholderContext extends ParserRuleContext {
		public TerminalNode GPS_COORDINATES() { return getToken(us255Parser.GPS_COORDINATES, 0); }
		public LocationPlaceholderContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_locationPlaceholder; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterLocationPlaceholder(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitLocationPlaceholder(this);
		}
	}

	public final LocationPlaceholderContext locationPlaceholder() throws RecognitionException {
		LocationPlaceholderContext _localctx = new LocationPlaceholderContext(_ctx, getState());
		enterRule(_localctx, 22, RULE_locationPlaceholder);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(88);
			match(GPS_COORDINATES);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class TimePlaceholderContext extends ParserRuleContext {
		public TerminalNode TIME_PLACEHOLDER() { return getToken(us255Parser.TIME_PLACEHOLDER, 0); }
		public TimePlaceholderContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_timePlaceholder; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterTimePlaceholder(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitTimePlaceholder(this);
		}
	}

	public final TimePlaceholderContext timePlaceholder() throws RecognitionException {
		TimePlaceholderContext _localctx = new TimePlaceholderContext(_ctx, getState());
		enterRule(_localctx, 24, RULE_timePlaceholder);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(90);
			match(TIME_PLACEHOLDER);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class DurationPlaceholderContext extends ParserRuleContext {
		public TerminalNode DURATION_PLACEHOLDER() { return getToken(us255Parser.DURATION_PLACEHOLDER, 0); }
		public DurationPlaceholderContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_durationPlaceholder; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterDurationPlaceholder(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitDurationPlaceholder(this);
		}
	}

	public final DurationPlaceholderContext durationPlaceholder() throws RecognitionException {
		DurationPlaceholderContext _localctx = new DurationPlaceholderContext(_ctx, getState());
		enterRule(_localctx, 26, RULE_durationPlaceholder);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(92);
			match(DURATION_PLACEHOLDER);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ModelPlaceholderContext extends ParserRuleContext {
		public TerminalNode MODEL_PLACEHOLDER() { return getToken(us255Parser.MODEL_PLACEHOLDER, 0); }
		public ModelPlaceholderContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_modelPlaceholder; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterModelPlaceholder(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitModelPlaceholder(this);
		}
	}

	public final ModelPlaceholderContext modelPlaceholder() throws RecognitionException {
		ModelPlaceholderContext _localctx = new ModelPlaceholderContext(_ctx, getState());
		enterRule(_localctx, 28, RULE_modelPlaceholder);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(94);
			match(MODEL_PLACEHOLDER);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class QuantityPlaceholderContext extends ParserRuleContext {
		public TerminalNode QUANTITY_PLACEHOLDER() { return getToken(us255Parser.QUANTITY_PLACEHOLDER, 0); }
		public QuantityPlaceholderContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_quantityPlaceholder; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterQuantityPlaceholder(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitQuantityPlaceholder(this);
		}
	}

	public final QuantityPlaceholderContext quantityPlaceholder() throws RecognitionException {
		QuantityPlaceholderContext _localctx = new QuantityPlaceholderContext(_ctx, getState());
		enterRule(_localctx, 30, RULE_quantityPlaceholder);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(96);
			match(QUANTITY_PLACEHOLDER);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class PositionPlaceholderContext extends ParserRuleContext {
		public TerminalNode POSITION_PLACEHOLDER() { return getToken(us255Parser.POSITION_PLACEHOLDER, 0); }
		public PositionPlaceholderContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_positionPlaceholder; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterPositionPlaceholder(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitPositionPlaceholder(this);
		}
	}

	public final PositionPlaceholderContext positionPlaceholder() throws RecognitionException {
		PositionPlaceholderContext _localctx = new PositionPlaceholderContext(_ctx, getState());
		enterRule(_localctx, 32, RULE_positionPlaceholder);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(98);
			match(POSITION_PLACEHOLDER);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class FigurePlaceholderContext extends ParserRuleContext {
		public TerminalNode FIGURE_NAME_PLACEHOLDER() { return getToken(us255Parser.FIGURE_NAME_PLACEHOLDER, 0); }
		public FigurePlaceholderContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_figurePlaceholder; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterFigurePlaceholder(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitFigurePlaceholder(this);
		}
	}

	public final FigurePlaceholderContext figurePlaceholder() throws RecognitionException {
		FigurePlaceholderContext _localctx = new FigurePlaceholderContext(_ctx, getState());
		enterRule(_localctx, 34, RULE_figurePlaceholder);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(100);
			match(FIGURE_NAME_PLACEHOLDER);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class HeadingContext extends ParserRuleContext {
		public TerminalNode LIST_HEADER() { return getToken(us255Parser.LIST_HEADER, 0); }
		public HeadingContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_heading; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterHeading(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitHeading(this);
		}
	}

	public final HeadingContext heading() throws RecognitionException {
		HeadingContext _localctx = new HeadingContext(_ctx, getState());
		enterRule(_localctx, 36, RULE_heading);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(102);
			match(LIST_HEADER);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ItemContext extends ParserRuleContext {
		public TerminalNode LIST_ITEM() { return getToken(us255Parser.LIST_ITEM, 0); }
		public ItemContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_item; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterItem(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitItem(this);
		}
	}

	public final ItemContext item() throws RecognitionException {
		ItemContext _localctx = new ItemContext(_ctx, getState());
		enterRule(_localctx, 38, RULE_item);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(104);
			match(LIST_ITEM);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ContentContext extends ParserRuleContext {
		public List<HeadingContext> heading() {
			return getRuleContexts(HeadingContext.class);
		}
		public HeadingContext heading(int i) {
			return getRuleContext(HeadingContext.class,i);
		}
		public List<ItemContext> item() {
			return getRuleContexts(ItemContext.class);
		}
		public ItemContext item(int i) {
			return getRuleContext(ItemContext.class,i);
		}
		public List<TextContext> text() {
			return getRuleContexts(TextContext.class);
		}
		public TextContext text(int i) {
			return getRuleContext(TextContext.class,i);
		}
		public List<PlaceholderContext> placeholder() {
			return getRuleContexts(PlaceholderContext.class);
		}
		public PlaceholderContext placeholder(int i) {
			return getRuleContext(PlaceholderContext.class,i);
		}
		public ContentContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_content; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterContent(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitContent(this);
		}
	}

	public final ContentContext content() throws RecognitionException {
		ContentContext _localctx = new ContentContext(_ctx, getState());
		enterRule(_localctx, 40, RULE_content);
		try {
			int _alt;
			enterOuterAlt(_localctx, 1);
			{
			setState(110); 
			_errHandler.sync(this);
			_alt = 1;
			do {
				switch (_alt) {
				case 1:
					{
					setState(110);
					_errHandler.sync(this);
					switch (_input.LA(1)) {
					case LIST_HEADER:
						{
						setState(106);
						heading();
						}
						break;
					case LIST_ITEM:
						{
						setState(107);
						item();
						}
						break;
					case TEXT:
						{
						setState(108);
						text();
						}
						break;
					case COMPANY_NAME:
					case COMPANY_NAME_BRACKET:
					case ADDRESS_PLACEHOLDER:
					case VAT_PLACEHOLDER:
					case PROPOSAL_NUMBER:
					case SHOW_PROPOSAL_NUMBER:
					case DATE_PLACEHOLDER:
					case LINK_PLACEHOLDER:
					case INSURANCE_PLACEHOLDER:
					case CRM_MANAGER_NAME:
					case CUSTOMER_REP_NAME:
					case GPS_COORDINATES:
					case TIME_PLACEHOLDER:
					case DURATION_PLACEHOLDER:
					case MODEL_PLACEHOLDER:
					case QUANTITY_PLACEHOLDER:
					case POSITION_PLACEHOLDER:
					case FIGURE_NAME_PLACEHOLDER:
						{
						setState(109);
						placeholder();
						}
						break;
					default:
						throw new NoViableAltException(this);
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				setState(112); 
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,3,_ctx);
			} while ( _alt!=2 && _alt!= ATN.INVALID_ALT_NUMBER );
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class BlockContext extends ParserRuleContext {
		public List<ContentContext> content() {
			return getRuleContexts(ContentContext.class);
		}
		public ContentContext content(int i) {
			return getRuleContext(ContentContext.class,i);
		}
		public PageBreakContext pageBreak() {
			return getRuleContext(PageBreakContext.class,0);
		}
		public BlockContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_block; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterBlock(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitBlock(this);
		}
	}

	public final BlockContext block() throws RecognitionException {
		BlockContext _localctx = new BlockContext(_ctx, getState());
		enterRule(_localctx, 42, RULE_block);
		int _la;
		try {
			int _alt;
			enterOuterAlt(_localctx, 1);
			{
			setState(115); 
			_errHandler.sync(this);
			_alt = 1;
			do {
				switch (_alt) {
				case 1:
					{
					{
					setState(114);
					content();
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				setState(117); 
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,4,_ctx);
			} while ( _alt!=2 && _alt!= ATN.INVALID_ALT_NUMBER );
			setState(120);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==PAGE_BREAK) {
				{
				setState(119);
				pageBreak();
				}
			}

			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class PageBreakContext extends ParserRuleContext {
		public TerminalNode PAGE_BREAK() { return getToken(us255Parser.PAGE_BREAK, 0); }
		public PageBreakContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_pageBreak; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).enterPageBreak(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof us255Listener ) ((us255Listener)listener).exitPageBreak(this);
		}
	}

	public final PageBreakContext pageBreak() throws RecognitionException {
		PageBreakContext _localctx = new PageBreakContext(_ctx, getState());
		enterRule(_localctx, 44, RULE_pageBreak);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(122);
			match(PAGE_BREAK);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	public static final String _serializedATN =
		"\u0004\u0001\u0017}\u0002\u0000\u0007\u0000\u0002\u0001\u0007\u0001\u0002"+
		"\u0002\u0007\u0002\u0002\u0003\u0007\u0003\u0002\u0004\u0007\u0004\u0002"+
		"\u0005\u0007\u0005\u0002\u0006\u0007\u0006\u0002\u0007\u0007\u0007\u0002"+
		"\b\u0007\b\u0002\t\u0007\t\u0002\n\u0007\n\u0002\u000b\u0007\u000b\u0002"+
		"\f\u0007\f\u0002\r\u0007\r\u0002\u000e\u0007\u000e\u0002\u000f\u0007\u000f"+
		"\u0002\u0010\u0007\u0010\u0002\u0011\u0007\u0011\u0002\u0012\u0007\u0012"+
		"\u0002\u0013\u0007\u0013\u0002\u0014\u0007\u0014\u0002\u0015\u0007\u0015"+
		"\u0002\u0016\u0007\u0016\u0001\u0000\u0004\u00000\b\u0000\u000b\u0000"+
		"\f\u00001\u0001\u0000\u0001\u0000\u0001\u0001\u0001\u0001\u0001\u0002"+
		"\u0001\u0002\u0001\u0002\u0001\u0002\u0001\u0002\u0001\u0002\u0001\u0002"+
		"\u0001\u0002\u0001\u0002\u0001\u0002\u0001\u0002\u0001\u0002\u0001\u0002"+
		"\u0001\u0002\u0001\u0002\u0003\u0002G\b\u0002\u0001\u0003\u0001\u0003"+
		"\u0001\u0004\u0001\u0004\u0001\u0005\u0001\u0005\u0001\u0006\u0001\u0006"+
		"\u0001\u0007\u0001\u0007\u0001\b\u0001\b\u0001\t\u0001\t\u0001\n\u0001"+
		"\n\u0001\u000b\u0001\u000b\u0001\f\u0001\f\u0001\r\u0001\r\u0001\u000e"+
		"\u0001\u000e\u0001\u000f\u0001\u000f\u0001\u0010\u0001\u0010\u0001\u0011"+
		"\u0001\u0011\u0001\u0012\u0001\u0012\u0001\u0013\u0001\u0013\u0001\u0014"+
		"\u0001\u0014\u0001\u0014\u0001\u0014\u0004\u0014o\b\u0014\u000b\u0014"+
		"\f\u0014p\u0001\u0015\u0004\u0015t\b\u0015\u000b\u0015\f\u0015u\u0001"+
		"\u0015\u0003\u0015y\b\u0015\u0001\u0016\u0001\u0016\u0001\u0016\u0000"+
		"\u0000\u0017\u0000\u0002\u0004\u0006\b\n\f\u000e\u0010\u0012\u0014\u0016"+
		"\u0018\u001a\u001c\u001e \"$&(*,\u0000\u0003\u0001\u0000\u0002\u0003\u0001"+
		"\u0000\u0006\u0007\u0001\u0000\u000b\fz\u0000/\u0001\u0000\u0000\u0000"+
		"\u00025\u0001\u0000\u0000\u0000\u0004F\u0001\u0000\u0000\u0000\u0006H"+
		"\u0001\u0000\u0000\u0000\bJ\u0001\u0000\u0000\u0000\nL\u0001\u0000\u0000"+
		"\u0000\fN\u0001\u0000\u0000\u0000\u000eP\u0001\u0000\u0000\u0000\u0010"+
		"R\u0001\u0000\u0000\u0000\u0012T\u0001\u0000\u0000\u0000\u0014V\u0001"+
		"\u0000\u0000\u0000\u0016X\u0001\u0000\u0000\u0000\u0018Z\u0001\u0000\u0000"+
		"\u0000\u001a\\\u0001\u0000\u0000\u0000\u001c^\u0001\u0000\u0000\u0000"+
		"\u001e`\u0001\u0000\u0000\u0000 b\u0001\u0000\u0000\u0000\"d\u0001\u0000"+
		"\u0000\u0000$f\u0001\u0000\u0000\u0000&h\u0001\u0000\u0000\u0000(n\u0001"+
		"\u0000\u0000\u0000*s\u0001\u0000\u0000\u0000,z\u0001\u0000\u0000\u0000"+
		".0\u0003*\u0015\u0000/.\u0001\u0000\u0000\u000001\u0001\u0000\u0000\u0000"+
		"1/\u0001\u0000\u0000\u000012\u0001\u0000\u0000\u000023\u0001\u0000\u0000"+
		"\u000034\u0005\u0000\u0000\u00014\u0001\u0001\u0000\u0000\u000056\u0005"+
		"\u0017\u0000\u00006\u0003\u0001\u0000\u0000\u00007G\u0003\u0006\u0003"+
		"\u00008G\u0003\b\u0004\u00009G\u0003\n\u0005\u0000:G\u0003\f\u0006\u0000"+
		";G\u0003\u000e\u0007\u0000<G\u0003\u0010\b\u0000=G\u0003\u0012\t\u0000"+
		">G\u0003\u0014\n\u0000?G\u0003\u0016\u000b\u0000@G\u0003\u0018\f\u0000"+
		"AG\u0003\u001a\r\u0000BG\u0003\u001c\u000e\u0000CG\u0003\u001e\u000f\u0000"+
		"DG\u0003 \u0010\u0000EG\u0003\"\u0011\u0000F7\u0001\u0000\u0000\u0000"+
		"F8\u0001\u0000\u0000\u0000F9\u0001\u0000\u0000\u0000F:\u0001\u0000\u0000"+
		"\u0000F;\u0001\u0000\u0000\u0000F<\u0001\u0000\u0000\u0000F=\u0001\u0000"+
		"\u0000\u0000F>\u0001\u0000\u0000\u0000F?\u0001\u0000\u0000\u0000F@\u0001"+
		"\u0000\u0000\u0000FA\u0001\u0000\u0000\u0000FB\u0001\u0000\u0000\u0000"+
		"FC\u0001\u0000\u0000\u0000FD\u0001\u0000\u0000\u0000FE\u0001\u0000\u0000"+
		"\u0000G\u0005\u0001\u0000\u0000\u0000HI\u0007\u0000\u0000\u0000I\u0007"+
		"\u0001\u0000\u0000\u0000JK\u0005\u0004\u0000\u0000K\t\u0001\u0000\u0000"+
		"\u0000LM\u0005\u0005\u0000\u0000M\u000b\u0001\u0000\u0000\u0000NO\u0007"+
		"\u0001\u0000\u0000O\r\u0001\u0000\u0000\u0000PQ\u0005\b\u0000\u0000Q\u000f"+
		"\u0001\u0000\u0000\u0000RS\u0005\t\u0000\u0000S\u0011\u0001\u0000\u0000"+
		"\u0000TU\u0005\n\u0000\u0000U\u0013\u0001\u0000\u0000\u0000VW\u0007\u0002"+
		"\u0000\u0000W\u0015\u0001\u0000\u0000\u0000XY\u0005\r\u0000\u0000Y\u0017"+
		"\u0001\u0000\u0000\u0000Z[\u0005\u000e\u0000\u0000[\u0019\u0001\u0000"+
		"\u0000\u0000\\]\u0005\u000f\u0000\u0000]\u001b\u0001\u0000\u0000\u0000"+
		"^_\u0005\u0010\u0000\u0000_\u001d\u0001\u0000\u0000\u0000`a\u0005\u0011"+
		"\u0000\u0000a\u001f\u0001\u0000\u0000\u0000bc\u0005\u0012\u0000\u0000"+
		"c!\u0001\u0000\u0000\u0000de\u0005\u0013\u0000\u0000e#\u0001\u0000\u0000"+
		"\u0000fg\u0005\u0015\u0000\u0000g%\u0001\u0000\u0000\u0000hi\u0005\u0016"+
		"\u0000\u0000i\'\u0001\u0000\u0000\u0000jo\u0003$\u0012\u0000ko\u0003&"+
		"\u0013\u0000lo\u0003\u0002\u0001\u0000mo\u0003\u0004\u0002\u0000nj\u0001"+
		"\u0000\u0000\u0000nk\u0001\u0000\u0000\u0000nl\u0001\u0000\u0000\u0000"+
		"nm\u0001\u0000\u0000\u0000op\u0001\u0000\u0000\u0000pn\u0001\u0000\u0000"+
		"\u0000pq\u0001\u0000\u0000\u0000q)\u0001\u0000\u0000\u0000rt\u0003(\u0014"+
		"\u0000sr\u0001\u0000\u0000\u0000tu\u0001\u0000\u0000\u0000us\u0001\u0000"+
		"\u0000\u0000uv\u0001\u0000\u0000\u0000vx\u0001\u0000\u0000\u0000wy\u0003"+
		",\u0016\u0000xw\u0001\u0000\u0000\u0000xy\u0001\u0000\u0000\u0000y+\u0001"+
		"\u0000\u0000\u0000z{\u0005\u0014\u0000\u0000{-\u0001\u0000\u0000\u0000"+
		"\u00061Fnpux";
	public static final ATN _ATN =
		new ATNDeserializer().deserialize(_serializedATN.toCharArray());
	static {
		_decisionToDFA = new DFA[_ATN.getNumberOfDecisions()];
		for (int i = 0; i < _ATN.getNumberOfDecisions(); i++) {
			_decisionToDFA[i] = new DFA(_ATN.getDecisionState(i), i);
		}
	}
}