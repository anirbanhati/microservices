package com.eazybytes.cards.service.impl;

import java.util.Optional;
import java.util.Random;

import org.springframework.stereotype.Service;

import com.eazybytes.cards.constants.CardsConstants;
import com.eazybytes.cards.dto.CardsDto;
import com.eazybytes.cards.entity.Cards;
import com.eazybytes.cards.exception.CardAlreadyExistsException;
import com.eazybytes.cards.exception.ResourceNotFoundException;
import com.eazybytes.cards.mapper.CardsMapper;
import com.eazybytes.cards.repository.CardsRepository;
import com.eazybytes.cards.service.ICardsService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class CardsServiceImpl implements ICardsService {
CardsRepository cardsRepository;
	@Override
	public void createCard(String mobileNumber) {
		// TODO Auto-generated method stub
		Optional<Cards> cards=cardsRepository.findByMobileNumber(mobileNumber);
		if(cards.isPresent()) {
			throw new CardAlreadyExistsException(mobileNumber);
		}
		else {
			cardsRepository.save(createNewCard(mobileNumber));
		}
	}

	@Override
	public CardsDto fetchCard(String mobileNumber) {
		// TODO Auto-generated method stub
		Cards cards=cardsRepository.findByMobileNumber(mobileNumber).orElseThrow(
				()->new ResourceNotFoundException("Cards", "mobile Number", mobileNumber)
				);
		return CardsMapper.mapToCardsDto(cards,new CardsDto());
	}

	@Override
	public boolean updateCard(CardsDto cardsDto) {
		// TODO Auto-generated method stub
		Cards cards=cardsRepository.findByMobileNumber(cardsDto.getMobileNumber()).orElseThrow(
				()->new ResourceNotFoundException("Cards", "mobile Number", cardsDto.getMobileNumber())
				);
		CardsMapper.mapToCards(cardsDto, cards);
		cardsRepository.save(cards);
		return true;
	}

	@Override
	public boolean deleteCard(String mobileNumber) {
		// TODO Auto-generated method stub
		Cards cards=cardsRepository.findByMobileNumber(mobileNumber).orElseThrow(
				()->new ResourceNotFoundException("Cards", "mobile Number", mobileNumber)
				);
		cardsRepository.deleteById(cards.getCardId());
		return true;
	}
	private Cards createNewCard(String mobileNumber) {
        Cards newCard = new Cards();
        long randomCardNumber = 100000000000L + new Random().nextInt(900000000);
        newCard.setCardNumber(Long.toString(randomCardNumber));
        newCard.setMobileNumber(mobileNumber);
        newCard.setCardType(CardsConstants.CREDIT_CARD);
        newCard.setTotalLimit(CardsConstants.NEW_CARD_LIMIT);
        newCard.setAmountUsed(0);
        newCard.setAvailableAmount(CardsConstants.NEW_CARD_LIMIT);
        return newCard;
    }
}
